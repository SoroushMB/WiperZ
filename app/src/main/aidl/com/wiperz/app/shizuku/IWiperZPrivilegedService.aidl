package com.wiperz.app.shizuku;

import android.os.Bundle;
import android.os.ParcelFileDescriptor;

interface IWiperZPrivilegedService {
    void destroy();
    int getUid();
    Bundle listEntries(String path, int offset, int limit);
    Bundle statPath(String path);
    ParcelFileDescriptor openRead(String path);
    Bundle deleteScopedPath(String path);
    Bundle clearAppCache(String packageName);
    Bundle trimCaches(long targetBytes);
    Bundle uninstallPackage(String packageName, boolean keepData);
    Bundle installExistingPackage(String packageName);
    Bundle compilePackage(String packageName, String mode);
    Bundle runBgDexopt();
    Bundle forceStopPackage(String packageName);
}
