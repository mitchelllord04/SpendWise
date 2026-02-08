package com.example.sprint1.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprint1.model.FirestoreHelper;

public class UserProfileViewModel extends ViewModel {

    private final FirestoreHelper firestore = FirestoreHelper.getInstance();

    private final MutableLiveData<String> pfpUrl = new MutableLiveData<>();
    private final MutableLiveData<String> uploadStatus = new MutableLiveData<>();

    public LiveData<String> getProfileImageUrl() {
        return pfpUrl;
    }

    public LiveData<String> getUploadStatus() {
        return uploadStatus;
    }

    public void loadExistingProfile() {
        firestore.getProfilePicture(result ->
                pfpUrl.postValue(result != null ? result : "")
        );
    }

    public void uploadProfilePicture(String base64) {
        uploadStatus.postValue("Uploading...");
        firestore.saveProfilePicture(base64, () -> {
            pfpUrl.postValue(base64);
            uploadStatus.postValue("Profile picture updated");
        });
    }
}