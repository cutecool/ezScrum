package com.ezscrum.report.application.dto;

public record ReleaseBurndownPoint(String label, long sprintId, double idealPoint, Double realPoint) {
}