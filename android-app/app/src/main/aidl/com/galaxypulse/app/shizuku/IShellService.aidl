package com.galaxypulse.app.shizuku;

interface IShellService {
    void destroy() = 16777114;
    String runCommand(String command) = 1;
    int getUid() = 2;
}
