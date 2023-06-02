package com.biit.server.security.rest;

import com.biit.server.logger.RestServerLogger;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;

import java.net.InetAddress;
import java.net.NetworkInterface;


@Controller
public class NetworkController {

    public String getHostMac() {
        try {
            final InetAddress localHost = InetAddress.getLocalHost();
            final NetworkInterface ni = NetworkInterface.getByInetAddress(localHost);
            final byte[] hardwareAddress = ni.getHardwareAddress();
            final String[] hexadecimal = new String[hardwareAddress.length];
            for (int i = 0; i < hardwareAddress.length; i++) {
                hexadecimal[i] = String.format("%02X", hardwareAddress[i]);
            }
            return String.join("-", hexadecimal);
        } catch (Exception e) {
            RestServerLogger.debug(this.getClass().getName(), "No mac server found!");
        }
        return "";
    }

    public String getClientIP(HttpServletRequest httpRequest) {
        final String xfHeader = httpRequest.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return httpRequest.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
