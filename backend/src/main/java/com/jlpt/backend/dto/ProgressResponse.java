package com.jlpt.backend.dto;

import java.util.List;

public record ProgressResponse(Long daysPractised, List<TopicStat> topics) { }
