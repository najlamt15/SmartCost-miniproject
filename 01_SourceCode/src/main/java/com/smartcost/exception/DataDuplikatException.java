/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.exception;

public class DataDuplikatException extends RuntimeException {

    public DataDuplikatException(String pesan) {
        super(pesan);
    }

    public DataDuplikatException(String pesan, Throwable cause) {
        super(pesan, cause);
    }
}


