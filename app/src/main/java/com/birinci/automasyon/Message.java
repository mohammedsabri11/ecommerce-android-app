package com.birinci.automasyon;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageLoader;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

import androidx.collection.LruCache;

public class Message {
    //declare interface IResult object
    public static IResult mResultCallBack;
    //declare  Context 
    private static  Context mContext;

/*    public Server(Context mContext) {
        //  mContext
        this.mContext = mContext;

        //intalise interface IResult
        // this.mResultCallBack = (IResult) mContext;
    }*/

/*    public Server(Context mContext, int id) {
        //  mContext
        this.mContext = mContext;
        //intalise interface IResult
        this.mResultCallBack = (IResult) mContext;
    }*/

    //   post methode it handle HTTP request that will  be send
    // to server.The response from the server
    // is then return back to calling Activity 
    // using implemen interface 

    private static Message instance;
    private RequestQueue requestQueue;
    private ImageLoader imageLoader;
    //private static Context ctx;

    private Message(Context context) {
        mContext = context;
        requestQueue = getRequestQueue();

        imageLoader = new ImageLoader(requestQueue,
                new ImageLoader.ImageCache() {
                    private final LruCache<String, Bitmap>
                            cache = new LruCache<String, Bitmap>(20);

                    @Override
                    public Bitmap getBitmap(String url) {
                        return cache.get(url);
                    }

                    @Override
                    public void putBitmap(String url, Bitmap bitmap) {
                        cache.put(url, bitmap);
                    }
                });
    }

    public static synchronized Message getInstance(Context context, IResult iResult) {
        if (instance == null) {
            instance = new Message(context);
          //  mResultCallBack=(IResult)iResult;
        }
        return instance;
    }   public static synchronized Message getInstance(Context context) {
        if (instance == null) {
            instance = new Message(context);
            mResultCallBack=(IResult)context;
        }
        return instance;
    }

   /* public static synchronized Server getInstance(Context context,) {
        if (instance == null) {
            instance = new Server(context);
        }
        return instance;
    }*/
    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            // getApplicationContext() is key, it keeps you from leaking the
            // Activity or BroadcastReceiver if someone passes one in.
            requestQueue = Volley.newRequestQueue(mContext.getApplicationContext());
        }
        return requestQueue;
    }

    public <T> void addToRequestQueue(Request<T> req) {
        getRequestQueue().add(req);
    }

    public ImageLoader getImageLoader() {
        return imageLoader;
    }

}
