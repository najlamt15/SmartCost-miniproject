/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcost.exception;

public class InputTidakValidException extends RuntimeException {

    public InputTidakValidException(String pesan) {
        super(pesan);
    }

    public InputTidakValidException(String pesan, Throwable cause) {
        super(pesan, cause);
    }
}


