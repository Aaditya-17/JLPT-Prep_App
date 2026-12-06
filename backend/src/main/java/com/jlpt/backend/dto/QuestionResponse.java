package com.jlpt.backend.dto;

import java.util.List;

public record QuestionResponse(Long id, String type, String Text, List<String> options) { }
