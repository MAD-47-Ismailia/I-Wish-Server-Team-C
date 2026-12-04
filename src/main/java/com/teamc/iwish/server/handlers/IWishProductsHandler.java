package com.teamc.iwish.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.teamc.iwish.server.doa.ProductDOA;
import com.teamc.iwish.server.response.ResponseUtil;
import com.teamc.iwish.server.router.RequestHandler;

public class IWishProductsHandler implements RequestHandler {

    private final ProductDOA doa = new ProductDOA();

    @Override
    public void handle(HttpExchange exchange) throws Exception {
        switch (exchange.getRequestMethod()) {
            case "GET":
                ResponseUtil.sendJson(doa.findAll(), 200, exchange);
                break;
            default:
                ResponseUtil.sendError(405, "Method not allowed", exchange);
        }
    }
}