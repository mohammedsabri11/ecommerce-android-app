package com.birinci.automasyon;

public interface OnFragment {
    void onItemClick(String ButtonId);

    // void onItemClick(String ButtonId, int jobId);
    void onItemClick(Product product, int jobId);

}
