package com.greenacademy.doan.exception;

public class InvalidBannerPositionException extends RuntimeException {
    public InvalidBannerPositionException(String position) {
        super("Vị trí banner không hợp lệ: " + position);
    }
}
