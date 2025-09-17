<?php

require_once(dirname(__FILE__) . '/conf/config.php');
if ($_SERVER['REQUEST_METHOD'] == "POST") {
    switch ($_POST['op']) {



        case "AddProduct":
            $name = $_POST["name"] . ".jpg";
            $image = $_POST["image"];
            $decodedImage = base64_decode("$image");
            $is_save = file_put_contents("uploads/" . $name, $decodedImage);
            $response = array();
            if ($is_save !== false) {
                $productModel = new ProductModel('', $_POST['ProductName'], $_POST['Description'], $_POST['SerialNumber'], $name,  $_POST['productQr']);
                $place = new Product();
                $place->insert($productModel);
            } else {
                $response['status'] = 0;
                $response['msg'] = "Image failed to upload";
                echo json_encode($response);
            }


            break;


        case "updateProduct":
            $is_save = true;
            if (!empty($_POST['image'])) {
                $name = $_POST["name"];
                $image = $_POST["image"];
                $decodedImage = base64_decode("$image");
                $is_save = file_put_contents("uploads/" . $name, $decodedImage);
            }

            if ($is_save !== false) {
                $productModel = new ProductModel($_POST['ID'], $_POST['ProductName'], $_POST['Description'], $_POST['serialNumber'], $_POST["name"]);
                $place = new Product();
                $place->update($productModel);
            } else {
                $response = array();
                $response['status'] = 0;
                $response['msg'] = "Image failed to upload";
                echo json_encode($response);
            }
            break;


   

        case "GetProducts":
           
            $product = new Product();
         $product ->loadProducts();
            break;
            
       
      case "deleteProduct":
            if (!empty($_POST['productId'])) {
                $product = new Product();
                $product->delete($_POST['productId']);
            }
           

            break;
        
     

        default:
            break;
    }
} else {
    $json = array("status" => false, "msg" => "Request method not accepted");

    include_once('close.php');
}
?>




