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
import androidx.fragment.app.Fragment;

public class Server {
    //declare interface IResult object
    public static IResult mResultCallBack;
    //declare  Context 
    private static  Context mContext;
    private static Server instance;
    private RequestQueue requestQueue;
    private ImageLoader imageLoader;
    //private static Context ctx;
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
    public void post( int method,final Map<String, String> sParms, String Url_Request, final int REQUEST_ID) {
        //RequestQueue initialized
       // RequestQueue myRequest = Volley.newRequestQueue(mContext);

        //String Request initialized
       // int method=Request.Method.POST;
        StringRequest stringRequest = new StringRequest(method, Url_Request, new Response.Listener<String>() {
            @Override
            //On Successful Response Listener 
            public void onResponse(String response) {
                try {
                    // convert stringResponse to json object
                    JSONObject object = new JSONObject(response);
                    // check status Response id is true call interface method
                    //  onServerSuccess to 
                    // return response to calling Activity

                    if (object.getBoolean("status")) {
                        mResultCallBack.onServerSuccess(REQUEST_ID, object);
                    } else
                        // else Response is success  but status result  is false 
                        // we call interface method onServerError to 
                        // return response to calling Activity
                        mResultCallBack.onServerError(REQUEST_ID, object.getString("msg"));

                } catch (JSONException error) {
                    //if there is error catch will be handle it
                    // and we call interface method onServerError to 
                    // return response to calling Activity
                    mResultCallBack.onServerError(REQUEST_ID, mContext.getResources().getString(R.string.no_server_response) + error.getMessage());
                    Log.d("onResponse :", "onResponse:catch error " + error);
                    Log.d("onResponse :", "onResponse:catch error " + response);
                }
            }

        }, new Response.ErrorListener() {
            // handling on error listener method.
            // Error Listener – What will be told if there was a problem with your request.
            @Override
            public void onErrorResponse(VolleyError volleyError) {
                //if there was a problem with a request.
                // and we call interface method onServerError to 
                // return response to calling Activity
                String message = null;
                if (volleyError instanceof NetworkError) {
                    message = "Cannot connect to Internet...Please check your connection!";
                } else if (volleyError instanceof ServerError) {
                    message = "The server could not be found. Please try again after some time!!";
                } else if (volleyError instanceof AuthFailureError) {
                    message = "Cannot connect to Internet...Please check your connection!";
                } else if (volleyError instanceof ParseError) {
                    message = "Parsing error! Please try again after some time!!";
                } else if (volleyError instanceof NoConnectionError) {
                    message = "Cannot connect to Internet...Please check your connection!";
                } else if (volleyError instanceof TimeoutError) {
                    message = "Connection TimeOut! Please check your internet connection.";
                }else  {
                    message =volleyError.getMessage();
                }
                mResultCallBack.onServerError(REQUEST_ID, mContext.getResources().getString(R.string.no_server_response) + message);
                Log.d("onResponse :", "onResponse:onErrorResponse " + volleyError.getMessage());
            }
        }) {
            @Override
            //parameters that will be sended with request  
            protected Map<String, String> getParams() {

                return sParms;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS,
                0,  // maxNumRetries = 0 means no retry
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // calling a request queue method 
        // and passing our json object
        //Now the last step is to add your request to Request queue and rest volley will handle for you.
        addToRequestQueue(stringRequest);//(stringRequest);
    }
    

    private Server(Context context) {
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

    /*public static synchronized Server getInstance(Context context,IResult iResult) {
        if (instance == null) {
            instance = new Server(context);
          //  mResultCallBack=(IResult)iResult;
        }
        return instance;
    }   */
    public static synchronized Server getInstance(Context context) {
        if (instance == null) {
            instance = new Server(context);
            if (context instanceof BaseActivity) {
                mResultCallBack=(IResult)context;   
            }
         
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
