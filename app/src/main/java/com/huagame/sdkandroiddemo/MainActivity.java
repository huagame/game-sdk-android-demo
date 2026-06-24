package com.huagame.sdkandroiddemo;

import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.huagame.sdk.GameSDK;
import com.huagame.sdk.engine.SdkUiSystemUi;
import com.huagame.sdk.model.ProductDetails;
import com.huagame.sdk.model.PurchaseDetails;
import com.huagame.sdk.model.PurchaseItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        SdkUiSystemUi.applyGameImmersive(this);


        GameSDK.init(this, "game_client_luzhou");

        // 取消登录
        GameSDK.setOnLoginCancelListener(() -> Toast.makeText(this, "取消登录", Toast.LENGTH_SHORT).show());

        // 退出账户
        GameSDK.setOnLogoutListener(() -> Toast.makeText(this, "退出当前账户", Toast.LENGTH_SHORT).show());
    }

    public void onClickEnterGame(View view) {
        GameSDK.onLogin(
                (isLoggedIn, idToken, user) -> {
                    System.out.println("GameSDK.onEnterGame, isLoggedIn : " + isLoggedIn);
                    System.out.println("GameSDK.onEnterGame, idToken : " + idToken);
                    if (isLoggedIn) {
                        Toast.makeText(GameSDK.getActivity(), "已登录", Toast.LENGTH_SHORT)
                                .show();
                    }
                }
        );
    }

    public void onClickInGamePurchase(View view) {
        // 根据不同地区，会有最低支付金额限制
        Locale locale;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // 7.0及以上用新方法
            locale = getResources().getConfiguration().getLocales().get(0);
        } else {
            // 7.0以下用旧方法（向下兼容）
            locale = getResources().getConfiguration().locale;
        }
        String country = locale.getCountry();
        int amount = "KR".equals(country) ? 1500000 : 1000;
        List<PurchaseItem> items = new ArrayList<>();
        items.add(
                new PurchaseItem.Builder()
                        .setGoodsId("1")   // 商品ID，关联游戏id，道具id等
                        .setName("test_name")        // 商品名称
                        .setPrice((long) amount)         // 商品金额:单位x10000
                        .setQuantity(1)         // 数量
                        .build()
        );

        ApplicationInfo appInfo = getApplicationInfo();
        boolean isDebugMode = (appInfo.flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        String notifyUrl = isDebugMode ? "https://mqdev.huagame.com:8443/api/" : "https://sdk.huagame.com/api";

        PurchaseDetails purchaseDetails = new PurchaseDetails.Builder()
                .setCharacterOrderId("OrderNo")     // 充值角色订单号 (必填)
                .setCharacterId("playerId")         //充值角色ID (必填)
                .setAmount(amount)                     // 支付金额:单位x10000 (必填)
                .setNotifyUrl(notifyUrl + "/payment/notify-test")  // 回调地址 (必填)
                .setItems(items)                    // 购买道具 (必填)
                .build();
        GameSDK.onPayment(purchaseDetails);
    }

    public void onClickSwitchAccount(View view) {
        // 游戏端切换账户
        GameSDK.onSwitchAccount();
    }

    public void querySkuList(View view) {
        List<String> ids = new ArrayList<>();
        GameSDK.querySkuListV1(ids, (skuList) -> {
            for (ProductDetails item : skuList) {
                Log.d("querySkuListV1", "ProductId: " + item.getProductId() +
                        ", FormattedPrice: " + item.getOneTimePurchaseOfferDetails().getFormattedPrice());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        GameSDK.release();
    }
}