package com.base.cms.service;

import lombok.Data;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImportProgressService {

    private final Map<String, ImportJob> jobs = new ConcurrentHashMap<>();

    @Data
    public static class ImportJob {
        private String jobId;
        private int progress;
        private String status; // PROCESSING, DONE, ERROR
        private int successCount;
        private int failedCount;
        private String errorMessage;
        
        @JsonIgnore
        private byte[] reportData; // Excel file bytes if there are errors
    }

    public String createJob() {
        String jobId = java.util.UUID.randomUUID().toString();
        ImportJob job = new ImportJob();
        job.setJobId(jobId);
        job.setProgress(0);
        job.setStatus("PROCESSING");
        job.setSuccessCount(0);
        job.setFailedCount(0);
        jobs.put(jobId, job);
        return jobId;
    }

    public ImportJob getJob(String jobId) {
        return jobs.get(jobId);
    }

    public void updateProgress(String jobId, int progress) {
        ImportJob job = jobs.get(jobId);
        if (job != null) {
            job.setProgress(progress);
        }
    }

    public void completeJob(String jobId, int successCount, int failedCount, byte[] reportData) {
        ImportJob job = jobs.get(jobId);
        if (job != null) {
            job.setProgress(100);
            job.setStatus("DONE");
            job.setSuccessCount(successCount);
            job.setFailedCount(failedCount);
            job.setReportData(reportData);
        }
    }

    public void failJob(String jobId, String errorMessage) {
        ImportJob job = jobs.get(jobId);
        if (job != null) {
            job.setStatus("ERROR");
            job.setErrorMessage(errorMessage);
        }
    }

    public void removeJob(String jobId) {
        jobs.remove(jobId);
    }
}
