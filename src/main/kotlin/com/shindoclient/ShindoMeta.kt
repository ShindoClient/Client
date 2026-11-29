package com.shindoclient;

public class ShindoMeta {
    public static final String CLIENT_NAME = "Shindo";
    public static final String VERSION_NUMBER = "6.1";
    public static final int VERSION_IDENTIFIER = 6001;
    public static final String API = "https://cdn.shindoclient.com";
    public static final String SITE = "https://shindoclient.com";
    public static final String DISCORD_SERVER_MEMBER_COUNT_API = "";
    public static final Type BUILD_TYPE = Type.DEV;


    public enum Type {
        DEV("Development"), ALPHA("Alpha"), BETA("Beta"), RELEASE("Release"), SPECIAL("Special");

        public final String kind;

        Type(String kind) {
            this.kind = kind;
        }
    }
}
