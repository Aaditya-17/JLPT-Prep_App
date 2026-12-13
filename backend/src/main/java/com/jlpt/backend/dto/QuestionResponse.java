package com.jlpt.backend.dto;

import java.util.List;

public record QuestionResponse(Long id, String type, String Text, String passage, List<String> options) { }
