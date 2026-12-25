package com.eterate.common.dto;

public record StepPosition(int position) {

    public static final StepPosition START = new StepPosition(0);
}
