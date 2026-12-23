/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uc15.sharpWeb.exception;


public class ResourceNotFoundException extends RuntimeException{
    
     public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }
}
