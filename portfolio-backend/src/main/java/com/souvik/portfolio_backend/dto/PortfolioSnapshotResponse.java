package com.souvik.portfolio_backend.dto;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
public record PortfolioSnapshotResponse(UUID profileId,long revision,int schemaVersion,Instant publishedAt,Map<String,Object> payload) {}
