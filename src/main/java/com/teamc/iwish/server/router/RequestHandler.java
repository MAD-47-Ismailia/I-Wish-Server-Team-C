/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.teamc.iwish.server.router;
import com.sun.net.httpserver.HttpExchange;
//import java.io.IOException;

/**
 *
 * @author DAR_MR
 */
public interface RequestHandler {
    void handle(HttpExchange exchange ) 
           throws  Exception;
}
 