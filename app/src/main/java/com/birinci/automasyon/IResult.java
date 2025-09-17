package com.birinci.automasyon;

import org.json.JSONObject;

public interface IResult {
    public void onServerSuccess(int REQUEST_ID, JSONObject jsonObject);

    public void onServerError(int REQUEST_ID, String error);
}
