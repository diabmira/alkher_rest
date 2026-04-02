package com.dineeasy.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

public class FirebaseHelper {
    /** Must match {@code storage_bucket} in {@code google-services.json} (gs://…). */
    private static final String STORAGE_GS_URL = "gs://dineeasy-dfdf4.firebasestorage.app";

    private static final FirebaseAuth auth = FirebaseAuth.getInstance();
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final FirebaseStorage storage = FirebaseStorage.getInstance(STORAGE_GS_URL);

    public static FirebaseAuth auth() { return auth; }
    public static FirebaseFirestore db() { return db; }
    public static FirebaseStorage storage() { return storage; }
}
