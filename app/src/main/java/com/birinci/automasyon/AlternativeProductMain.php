<?php

require_once(dirname(__FILE__) . '/conf/config.php');
if ($_SERVER['REQUEST_METHOD'] == "POST") {
    switch ($_POST['op']) {

         case "AssignAlternative":
           
            $alternativeProduct = new AlternativeProduct();
             $alternativeProduct->insert($_POST['productId'],$_POST['AlternativeId']);
            break; 
          case "GetProductsAlternative":
           
            $alternativeProduct = new AlternativeProduct();
             $alternativeProduct->getAlternative($_POST['productId']);
            break; 
        
        case "GetProducts":
           
            $alternativeProduct = new AlternativeProduct();
             $alternativeProduct->get($_POST['productId']);
            break; 
        case "GetProductByQr":
           
            $alternativeProduct = new AlternativeProduct();
             $alternativeProduct ->SearchProductByQr($_POST['productQr']);
            break;
        
         case "SearchProduct":
                       
            $alternativeProduct  = new AlternativeProduct();
            $alternativeProduct ->SearchProductBySerial($_POST['product']);
              break;
       
       case "deleteAlternativeProduct":
                            
                 $alternativeProduct  = new AlternativeProduct();
                 $alternativeProduct ->delete($_POST['ProductId'],$_POST['AlternativeId']);
                   break;
        
     

        default:
            break;
    }
} else {
    $json = array("status" => false, "msg" => "Request method not accepted");

    include_once('close.php');
}
?>




