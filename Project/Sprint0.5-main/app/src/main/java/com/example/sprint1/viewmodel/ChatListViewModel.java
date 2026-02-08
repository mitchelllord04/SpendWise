package com.example.sprint1.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprint1.model.Chat;
import com.example.sprint1.model.FirestoreHelper;

import java.util.List;

public class ChatListViewModel extends ViewModel {

    private final MutableLiveData<List<Chat>> chats = new MutableLiveData<>();
    private final FirestoreHelper firestore = FirestoreHelper.getInstance();

    public LiveData<List<Chat>> getChats() {
        return chats;
    }

    public void loadChats() {
        firestore.getAllChats(chats::postValue, e -> {});
    }
}