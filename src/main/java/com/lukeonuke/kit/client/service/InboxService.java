package com.lukeonuke.kit.client.service;

import com.lukeonuke.kit.client.model.InboxedMessageModel;
import lombok.Getter;

import java.util.LinkedList;

public class InboxService {
    private static InboxService instance;

    public static InboxService getInstance() {
        if (instance == null) {
            instance = new InboxService();
        }
        return instance;
    }

    @Getter
    private final LinkedList<InboxedMessageModel> inbox = new LinkedList<>();
}
