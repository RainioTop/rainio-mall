package top.rainio.common;

import com.xxl.tool.http.IPTool;

import java.net.InetAddress;

public class main {
    public static void main(String[] args) {
        InetAddress localAddress = IPTool.getLocalAddress();
        System.out.println(localAddress);
    }
}
