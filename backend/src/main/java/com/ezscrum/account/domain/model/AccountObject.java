package com.ezscrum.account.domain.model;

public class AccountObject {

    private static final int DEFAULT_VALUE = -1;

    private long id = DEFAULT_VALUE;
    private String username = "";
    private String password = "";
    private String email = "";
    private String nickName = "";
    private boolean enable = false;
    private long createTime = DEFAULT_VALUE;
    private long updateTime = DEFAULT_VALUE;

    public AccountObject() {
    }

    public AccountObject(long id, String username) {
        this.id = id;
        this.username = username;
    }

    public AccountObject(String username) {
        this.username = username;
    }

    public long getId() {
        return id;
    }

    public AccountObject setId(long id) {
        this.id = id;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public AccountObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public AccountObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public AccountObject setPassword(String password) {
        this.password = password;
        return this;
    }

    public String getUsername() {
        return username;
    }

    public AccountObject setUsername(String username) {
        this.username = username;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public AccountObject setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getNickName() {
        return nickName;
    }

    public String getDisplayName() {
        if (username != null && !username.trim().isEmpty()) {
            return username;
        }
        return nickName != null ? nickName : "";
    }

    public AccountObject setNickName(String nickName) {
        this.nickName = nickName;
        return this;
    }

    public boolean getEnable() {
        return enable;
    }

    public AccountObject setEnable(boolean enable) {
        this.enable = enable;
        return this;
    }
}
