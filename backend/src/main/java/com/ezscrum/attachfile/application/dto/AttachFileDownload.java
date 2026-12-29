package com.ezscrum.attachfile.application.dto;

public record AttachFileDownload(String fileName, String contentType, byte[] content) {
}