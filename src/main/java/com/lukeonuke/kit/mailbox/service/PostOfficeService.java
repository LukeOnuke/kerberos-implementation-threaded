package com.lukeonuke.kit.mailbox.service;


import java.util.ArrayList;
import java.util.HashMap;

public class PostOfficeService {
    private HashMap<String, ArrayList<byte[]>> postOffice;

    private static PostOfficeService instance = null;

    public PostOfficeService() {
        postOffice = new HashMap<>();
    }

    public static PostOfficeService getInstance() {
        if (instance == null) {
            instance = new PostOfficeService();
        }
        return instance;
    }

    public ArrayList<byte[]> getPost(String username){
        ArrayList<byte[]> result = postOffice.getOrDefault(username, new ArrayList<>());;
        postOffice.remove(username);
        return result;
    }

    public void addPost(String username, ArrayList<byte[]> post){
        ArrayList<byte[]> currentPost = getPost(username);
        currentPost.addAll(post);
        postOffice.put(username, currentPost);
    }

}
