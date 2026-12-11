/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.server.services;

import com.teamc.iwish.server.doa.NotificationDOA;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 *
 * @author DAR_MR
 */
public class NotificationService {

    private final NotificationDOA doa = new NotificationDOA();

   
    public int notifyContributorsIfCompleted(int wishOwnerId, int productId) throws SQLException {
        if (!doa.isItemCompleted(wishOwnerId, productId)) {
            return 0;
        }
        return doa.notifyContributors(wishOwnerId, productId);
    }

    public List<Map<String, Object>> getUserNotifications(int userId) throws SQLException {
        return doa.findByUserId(userId);
    }
}
