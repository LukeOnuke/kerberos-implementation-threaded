package com.lukeonuke.kit.server.service;

import com.lukeonuke.kit.server.model.UserModel;

import java.util.HashMap;
import java.util.HexFormat;

public class UserService {
    private final HashMap<String, UserModel> users = new HashMap<>();
    private static UserService instance;

    public UserService() {
        users.put("alice", new UserModel(
                "alice",
                HexFormat.of().parseHex("6384e2b2184bcbf58eccf10ca7a6563c") //alice
        ));
        users.put("bob", new UserModel(
                "bob",
                HexFormat.of().parseHex("9f9d51bc70ef21ca5c14f307980a29d8") //bob
        ));
        users.put("mailbox", new UserModel(
                "mailbox",
                HexFormat.of().parseHex("729e78ea31a64edbe403f9edcbd82602") //mailbox
        ));
    }

    public static UserService getInstance(){
        if(instance == null) instance = new UserService();
        return instance;
    }

    public UserModel getUser(String username){
        return users.get(username);
    }
}
