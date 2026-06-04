# Setup K8s for CMS using k3d
# Detects available runtime: Docker Desktop or Podman
# No admin required for k3d itself
# Run: .\setup-k8s.ps1

param(
    [switch]$Reset   # Delete existing cluster and recreate
)

# "Continue" instead of "Stop": native executables (docker, podman, k3d, kubectl)
# write to stderr for progress/info; PowerShell 5.1 wraps those as NativeCommandError
# objects which would terminate the script with "Stop". Explicit $LASTEXITCODE checks
# handle all real error conditions.
$ErrorActionPreference = "Continue"

function Step  { Write-Host ("`n==> " + $args) -ForegroundColor Cyan }
function OK    { Write-Host "    OK" -ForegroundColor Green }
function Warn  { Write-Host ("    !! " + $args) -ForegroundColor Yellow }
function Fatal { Write-Host ("`n    FAIL: " + $args) -ForegroundColor Red; exit 1 }

$K3D_VERSION  = "v5.7.4"
$CLUSTER_NAME = "cms-cluster"
$K3D_BIN_DIR  = "$env:USERPROFILE\.local\bin"
$K3D_EXE      = "$K3D_BIN_DIR\k3d.exe"

$PORTS = @(
    "30080:30080",
    "30090:30090",
    "30300:30300",
    "30561:30561",
    "30820:30820"
)

# ── STEP 1: Detect container runtime ─────────────────────────
Step "Detecting container runtime"

$useDocker = $false
$usePodman = $false

# Check Docker Desktop first
$dockerExe = Get-Command docker -ErrorAction SilentlyContinue
if ($dockerExe) {
    docker info *>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        $useDocker = $true
        Write-Host "    Runtime: Docker Desktop"
        docker --version
    } else {
        Warn "Docker found but daemon is not running. Start Docker Desktop first."
    }
}

# Fallback: check Podman
if (-not $useDocker) {
    $podmanExe = Get-Command podman -ErrorAction SilentlyContinue
    if ($podmanExe) {
        podman info *>&1 | Out-Null
        if ($LASTEXITCODE -eq 0) {
            $usePodman = $true
            Write-Host "    Runtime: Podman"
            podman --version

            # Point k3d to Podman socket
            $machineInfo = podman machine inspect podman-machine-default *>&1 | ConvertFrom-Json
            $pipePath = $machineInfo.ConnectionInfo.PodmanPipe.Path
            if (-not $pipePath) { $pipePath = "//./pipe/podman-machine-default" }
            $env:DOCKER_HOST = "npipe://" + ($pipePath -replace "\\", "/")
            Write-Host "    DOCKER_HOST = $env:DOCKER_HOST"

            # Read proxy from Podman VM so k3s containers can pull images through it.
            # Use printenv (not echo $VAR) to avoid PowerShell variable expansion issues.
            # Keep as array and filter per-line (don't -join before Where-Object).
            $script:podmanProxy = (podman machine ssh -- 'printenv HTTP_PROXY' 2>&1 |
                Where-Object { $_ -match "^https?://" } | Select-Object -First 1)
            if (-not $script:podmanProxy) { $script:podmanProxy = "" }
            if ($script:podmanProxy) { Write-Host "    Proxy detected: $script:podmanProxy" }
        }
    }
}

if (-not $useDocker -and -not $usePodman) {
    Write-Host ""
    Write-Host "  No container runtime found. Options:" -ForegroundColor Yellow
    Write-Host "  1. Start Docker Desktop (already installed) then re-run this script"
    Write-Host "  2. Install Podman from: https://github.com/containers/podman/releases"
    Write-Host "     Download: podman-X.X.X-setup.exe"
    Fatal "No container runtime available."
}

OK

# ── STEP 2: Download k3d ─────────────────────────────────────
Step "Installing k3d $K3D_VERSION"

if (-not (Test-Path $K3D_BIN_DIR)) {
    New-Item -ItemType Directory -Force -Path $K3D_BIN_DIR | Out-Null
}

if (Test-Path $K3D_EXE) {
    $existingVer = & $K3D_EXE version 2>&1 | Select-Object -First 1
    Write-Host "    k3d already installed: $existingVer"
} else {
    Write-Host "    Downloading k3d $K3D_VERSION..."
    $url = "https://github.com/k3d-io/k3d/releases/download/$K3D_VERSION/k3d-windows-amd64.exe"
    Invoke-WebRequest -Uri $url -OutFile $K3D_EXE -UseBasicParsing
    Write-Host "    Saved to: $K3D_EXE"
}

# Add to current session PATH
if ($env:PATH -notlike "*$K3D_BIN_DIR*") {
    $env:PATH = "$K3D_BIN_DIR;" + $env:PATH
}

# Persist to user PATH (no admin needed)
$userPath = [System.Environment]::GetEnvironmentVariable("PATH", "User")
if ($userPath -notlike "*$K3D_BIN_DIR*") {
    [System.Environment]::SetEnvironmentVariable("PATH", "$K3D_BIN_DIR;$userPath", "User")
    Write-Host "    Added to permanent PATH: $K3D_BIN_DIR"
}
OK

# ── STEP 3: Create cluster ────────────────────────────────────
Step "Checking cluster '$CLUSTER_NAME'"

$existing = (& $K3D_EXE cluster list --no-headers 2>&1) -join " "

if ($existing -like "*$CLUSTER_NAME*") {
    if ($Reset) {
        Write-Host "    -Reset: deleting existing cluster..."
        & $K3D_EXE cluster delete $CLUSTER_NAME
        if ($LASTEXITCODE -ne 0) { Fatal "Failed to delete cluster '$CLUSTER_NAME'" }
        $existing = ""
    } else {
        Warn "Cluster '$CLUSTER_NAME' already exists. Use -Reset to recreate."
    }
}

if ($existing -notlike "*$CLUSTER_NAME*") {
    Step "Creating cluster '$CLUSTER_NAME' with port mapping"
    $PORTS | ForEach-Object { Write-Host "      $_" }
    Write-Host ""

    $portArgs = $PORTS | ForEach-Object { "--port"; "$_@server:0" }

    # Pass corporate proxy into k3d nodes so containerd/k3s can pull images.
    # NO_PROXY uses comma-separated CIDR — covers pod/svc CIDRs and cluster-local DNS.
    # Also use registry.k8s.io for the pause image since it's reachable without proxy.
    $proxyArgs = @()
    $pauseArgs = @()
    if ($usePodman) {
        # pause image: use registry.k8s.io which is directly accessible
        $pauseArgs = @("--k3s-arg"; "--pause-image=registry.k8s.io/pause:3.6@server:0")
        if ($script:podmanProxy) {
            $noProxy = "localhost,127.0.0.1,127.0.0.0/8,10.0.0.0/8,172.16.0.0/12,192.168.0.0/16,.svc,.svc.cluster.local,kubernetes"
            $proxyArgs = @(
                "--env"; "HTTP_PROXY=$script:podmanProxy@server:0"
                "--env"; "HTTPS_PROXY=$script:podmanProxy@server:0"
                "--env"; "NO_PROXY=$noProxy@server:0"
            )
            Write-Host "    Injecting proxy into k3d nodes: $script:podmanProxy"
        }
    }

    & $K3D_EXE cluster create $CLUSTER_NAME @portArgs @proxyArgs @pauseArgs --agents 0 --wait
    if ($LASTEXITCODE -ne 0) { Fatal "k3d cluster create failed" }
}

OK

# ── STEP 4: Verify ───────────────────────────────────────────
Step "Verifying kubectl"

$ctx = (kubectl config current-context 2>&1) -join ""
if ($LASTEXITCODE -ne 0) { $ctx = "" }
Write-Host "    Context: $ctx"

if ($ctx -notlike "*$CLUSTER_NAME*") {
    # Merge k3d kubeconfig in case context is missing after cluster creation
    & $K3D_EXE kubeconfig merge $CLUSTER_NAME --kubeconfig-merge-default *>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Fatal "Cluster '$CLUSTER_NAME' has no nodes (broken state). Run: .\setup-k8s.ps1 -Reset"
    }
    kubectl config use-context "k3d-$CLUSTER_NAME"
}

# k3d+Podman on Windows sets server address to 0.0.0.0 (bind addr, not connect addr).
# TLS cert covers 127.0.0.1/localhost but not 0.0.0.0 — fix it to avoid Forbidden errors.
if ($usePodman) {
    $apiPort = (kubectl config view --minify -o jsonpath='{.clusters[0].cluster.server}') -replace '.*:(\d+)$','$1'
    kubectl config set-cluster "k3d-$CLUSTER_NAME" --server="https://127.0.0.1:$apiPort" | Out-Null
    Write-Host "    Fixed API server address: https://127.0.0.1:$apiPort"
}

kubectl get nodes
if ($LASTEXITCODE -ne 0) { Fatal "Cluster not ready" }
OK

# ── DONE ─────────────────────────────────────────────────────
Write-Host ""
Write-Host "=============================================" -ForegroundColor Green
Write-Host "  K8S CLUSTER READY" -ForegroundColor Green
Write-Host "=============================================" -ForegroundColor Green
Write-Host "  Cluster : $CLUSTER_NAME"
Write-Host "  Context : k3d-$CLUSTER_NAME"
Write-Host ""
Write-Host "  Deploy the full stack:"
Write-Host "    cd d:\MBV\cms"
Write-Host "    .\deploy.ps1"
Write-Host "=============================================" -ForegroundColor Green
