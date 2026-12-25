package com.tyranor.environment;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** 独立环境包：用户点一次后，按 Android 要求逐个确认安装缺失的运行时。 */
public class MainActivity extends Activity {
    private static final int REQUEST_INSTALL = 2401;
    private final String[] assets = {
        "Winlator-custom.apk",
        "MAGES-Impacto.apk",
        "Minori-runtime.apk",
        "RenPy-7.7.1-JoiPlay.apk",
        "RenPy-8.6.apk",
        "Age-runtime.apk",
        "EasyRPG-runtime.apk",
        "ShiinaRio-runtime.apk",
        "Yuris-runtime.apk",
        "Godot3-runtime.apk",
        "Godot4-runtime.apk",
        "RPGMaker-runtime.apk",
        "Ruffle-runtime.apk",
    };
    private final String[] packages = {
        "com.winlator",
        "com.tyranor.next.impacto",
        "com.tyranor.next.minori",
        "cyou.joiplay.runtime.renpy.v7d7d1",
        "com.tyranor.runtime.renpy86",
        "com.tyranor.next.age",
        "com.tyranor.next.easyrpg",
        "com.tyranor.next.shiinario",
        "com.tyranor.next.yuris",
        "cyou.joiplay.runtime.godot3",
        "cyou.joiplay.runtime.godot4",
        "cyou.joiplay.runtime.rpgmaker",
        "cyou.joiplay.runtime.ruffle",
    };
    private TextView status;
    private Button install;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("GalgameBox 环境包");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, 32, 0, 32);
        root.addView(status);

        install = new Button(this);
        install.setText("一键安装缺少的组件");
        install.setOnClickListener(v -> startMissing());
        root.addView(install, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private boolean installed(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private void refreshStatus() {
        int missing = 0;
        for (String packageName : packages) {
            if (!installed(packageName)) {
                missing++;
            }
        }
        status.setText(missing == 0
            ? "所有运行时组件已安装"
            : "缺少 " + missing + " 个组件；点击按钮后按系统提示逐个确认安装");
        install.setEnabled(true);
    }

    private void startMissing() {
        install.setEnabled(false);
        installNext(0);
    }

    private void installNext(int index) {
        while (index < packages.length && installed(packages[index])) {
            index++;
        }
        if (index >= packages.length) {
            refreshStatus();
            return;
        }
        final int current = index;
        status.setText("正在准备：" + assets[current]);
        new Thread(() -> {
            try {
                File out = new File(getCacheDir(), assets[current]);
                try (InputStream in = getAssets().open(assets[current]);
                     OutputStream os = new FileOutputStream(out)) {
                    byte[] buffer = new byte[1 << 20];
                    int count;
                    while ((count = in.read(buffer)) > 0) {
                        os.write(buffer, 0, count);
                    }
                }
                Uri uri = Uri.parse("content://" + getPackageName() + ".apks/" + assets[current]);
                Intent intent = new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                handler.post(() -> {
                    status.setText("等待系统确认：" + assets[current]);
                    startActivityForResult(intent, REQUEST_INSTALL);
                });
            } catch (Exception exception) {
                handler.post(() -> {
                    status.setText("安装失败：" + exception.getMessage());
                    install.setEnabled(true);
                });
            }
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_INSTALL) {
            return;
        }
        int current = 0;
        while (current < packages.length && installed(packages[current])) {
            current++;
        }
        // 系统安装器返回后，继续检查下一个缺失组件；若用户取消，停在当前状态。
        if (current > 0) {
            installNext(current);
        } else {
            status.setText("安装未完成；请确认系统安装提示");
            install.setEnabled(true);
        }
    }
}
