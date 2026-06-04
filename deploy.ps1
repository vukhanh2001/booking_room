# ============================================================
# CMS Full Observability Stack — Automated Deploy Script
# Target: Podman Desktop built-in Kubernetes
# Run: .\deploy.ps1 [flags]
#
# Flags:
#   -SkipBuild     : Skip image build + push (dùng image có sẵn)
#   -SkipLogging   : Skip ELK Stack
#   -SkipMonitoring: Skip Prometheus + Grafana
#   -SkipApm       : Skip APM Server
#   -OnlyCms       : Chỉ deploy CMS app (build + push + helm install)
#   -Down          : Xóa tất cả releases (rollback)
# ============================================================

param(
    [switch]$SkipBuild,
    [switch]$SkipLogging,
    [switch]$SkipMonitoring,
    [switch]$SkipApm,
    [switch]$OnlyCms,
    [switch]$Down
)

$ErrorActionPreference = "Continue"
Set-Location $PSScriptRoot

# ── Config ───────────────────────────────────────────────────
$IMAGE      = "kien05071995329/cms:latest"
$K3D_BIN    = "$env:USERPROFILE\.local\bin\k3d.exe"

# ── Auto-set DOCKER_HOST cho Podman (nếu chưa set) ──────────
if (-not $env:DOCKER_HOST -and (Get-Command podman -ErrorAction SilentlyContinue)) {
    $machineInfo = podman machine inspect podman-machine-default 2>$null | ConvertFrom-Json
    $pipe = $machineInfo.ConnectionInfo.PodmanPipe.Path
    if ($pipe) {
        $env:DOCKER_HOST = "npipe://" + ($pipe -replace "\\", "/")
        Write-Host "  [auto] DOCKER_HOST = $env:DOCKER_HOST" -ForegroundColor DarkGray
    }
}

# ── Thêm k3d vào PATH nếu cần ────────────────────────────────
if ((Test-Path $K3D_BIN) -and ($env:PATH -notlike "*\.local\bin*")) {
    $env:PATH = "$env:USERPROFILE\.local\bin;" + $env:PATH
}

# ── Helpers ──────────────────────────────────────────────────
function Step  { Write-Host "`n==> $args" -ForegroundColor Cyan }
function OK    { Write-Host "    OK" -ForegroundColor Green }
function Warn  { Write-Host "    !! $args" -ForegroundColor Yellow }
function Fatal { Write-Host "    FAIL: $args" -ForegroundColor Red; exit 1 }

function Invoke-Cmd {
    param([string]$Desc, [scriptblock]$Cmd)
    Write-Host "    $Desc..." -NoNewline
    & $Cmd
    if ($LASTEXITCODE -ne 0) { Fatal "$Desc failed (exit $LASTEXITCODE)" }
    Write-Host " done" -ForegroundColor Green
}

# ── Rollback (--down) ────────────────────────────────────────
if ($Down) {
    Step "Removing all Helm releases"
    helm uninstall cms          --ignore-not-found 2>$null
    helm uninstall apm-server   -n apm        --ignore-not-found 2>$null
    helm uninstall monitoring   -n monitoring --ignore-not-found 2>$null
    helm uninstall filebeat     -n logging    --ignore-not-found 2>$null
    helm uninstall kibana       -n logging    --ignore-not-found 2>$null
    helm uninstall elasticsearch -n logging   --ignore-not-found 2>$null
    Write-Host "`n All releases removed." -ForegroundColor Yellow
    exit 0
}

# ── Prerequisites check ──────────────────────────────────────
Step "Checking prerequisites"
@("kubectl", "helm", "podman") | ForEach-Object {
    if (-not (Get-Command $_ -ErrorAction SilentlyContinue)) {
        Fatal "$_ not found in PATH. Install it first."
    }
}

$ctx = kubectl config current-context 2>$null
Write-Host "    kubectl context: $ctx"
if ($ctx -notmatch "podman|kind|local|k3d") {
    Warn "Current context '$ctx' may not be a local K8s cluster. Proceed carefully."
}
OK

# ── Step 1: Build & Push Image ───────────────────────────────
if (-not $SkipBuild -and -not $OnlyCms) {
    Step "Build & push CMS image to Docker Hub"
    Invoke-Cmd "podman build" { podman build -t $IMAGE . }
    Invoke-Cmd "podman push"  { podman push $IMAGE }
} elseif ($OnlyCms -and -not $SkipBuild) {
    Step "Build & push CMS image (OnlyCms mode)"
    Invoke-Cmd "podman build" { podman build -t $IMAGE . }
    Invoke-Cmd "podman push"  { podman push $IMAGE }
} else {
    Warn "Skipping image build (using existing $IMAGE)"
}

# ── Step 2: Helm Repos ───────────────────────────────────────
Step "Add & update Helm repositories"
Invoke-Cmd "add elastic repo"       { helm repo add elastic https://helm.elastic.co 2>$null }
Invoke-Cmd "add prometheus repo"    { helm repo add prometheus-community https://prometheus-community.github.io/helm-charts 2>$null }
Invoke-Cmd "helm repo update"       { helm repo update }

# ── Step 3: Namespaces ───────────────────────────────────────
Step "Create namespaces (idempotent)"
@("logging", "monitoring", "apm") | ForEach-Object {
    kubectl create namespace $_ --dry-run=client -o yaml | kubectl apply -f - | Out-Null
    Write-Host "    namespace/$_ ready"
}

if ($OnlyCms) {
    # Chỉ deploy CMS, bỏ qua observability stack — jump to deploy_cms block below
    $SkipLogging    = $true
    $SkipMonitoring = $true
    $SkipApm        = $true
}

# ── Step 4: ELK Stack ────────────────────────────────────────
if (-not $SkipLogging) {
    Step "Deploy Elasticsearch (namespace: logging) — may take 3-5 min"
    Invoke-Cmd "helm install elasticsearch" {
        helm upgrade --install elasticsearch elastic/elasticsearch `
            -n logging -f helm/elasticsearch-values.yaml `
            --wait --timeout 6m
    }

    Step "Deploy Kibana (namespace: logging)"
    Invoke-Cmd "helm install kibana" {
        helm upgrade --install kibana elastic/kibana `
            -n logging -f helm/kibana-values.yaml `
            --wait --timeout 4m
    }

    Step "Deploy Filebeat (namespace: logging)"
    Invoke-Cmd "helm install filebeat" {
        helm upgrade --install filebeat elastic/filebeat `
            -n logging -f helm/filebeat-values.yaml
    }
} else {
    Warn "Skipping ELK Stack (-SkipLogging)"
}

# ── Step 5: Prometheus + Grafana ─────────────────────────────
if (-not $SkipMonitoring) {
    Step "Deploy Prometheus + Grafana (namespace: monitoring) — may take 3-5 min"
    Invoke-Cmd "helm install kube-prometheus-stack" {
        helm upgrade --install monitoring prometheus-community/kube-prometheus-stack `
            -n monitoring -f helm/prometheus-values.yaml `
            --wait --timeout 6m
    }
} else {
    Warn "Skipping Prometheus + Grafana (-SkipMonitoring)"
}

# ── Step 6: APM Server ───────────────────────────────────────
if (-not $SkipApm) {
    Step "Deploy APM Server (namespace: apm)"
    Invoke-Cmd "helm install apm-server" {
        helm upgrade --install apm-server elastic/apm-server `
            -n apm -f helm/apm-server-values.yaml `
            --wait --timeout 4m
    }
} else {
    Warn "Skipping APM Server (-SkipApm)"
}

# ── Step 7: CMS App ──────────────────────────────────────────
Step "Deploy CMS App (MySQL + Redis + Spring Boot) — namespace: default"
Invoke-Cmd "helm install cms" {
    helm upgrade --install cms ./helm/cms `
        --wait --timeout 6m
}

# ── Done ─────────────────────────────────────────────────────
Write-Host ""
Write-Host "=============================================" -ForegroundColor Green
Write-Host "  DEPLOY COMPLETE" -ForegroundColor Green
Write-Host "=============================================" -ForegroundColor Green
Write-Host ""
Write-Host "  CMS API    : http://localhost:30080/api/swagger-ui.html"
Write-Host "  Kibana     : http://localhost:30561"
Write-Host "  Grafana    : http://localhost:30300  (admin / admin123)"
Write-Host "  Prometheus : http://localhost:30090"
Write-Host "  APM        : http://localhost:30561/app/apm (via Kibana)"
Write-Host ""
Write-Host "  Useful commands:"
Write-Host "  kubectl get pods -A                    # all pods"
Write-Host "  kubectl logs -l app=cms -f             # CMS logs"
Write-Host "  kubectl describe pod -l app=cms        # pod details"
Write-Host "  helm upgrade cms ./helm/cms --set apm.enabled=false  # toggle APM"
Write-Host "=============================================" -ForegroundColor Green
