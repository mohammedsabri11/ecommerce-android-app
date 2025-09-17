<?php

class AlternativeProduct extends DAL {


    public function insert($product_id,$product_al_id) {

        $con = $this->dbconnect();
      
          
       
        $sql = "INSERT INTO product_alternatives (product_id,product_al_id) values( '$product_id','$product_al_id') ";
                $res = $con->query($sql);
        if ($res) {
             $sql2 = "INSERT INTO product_alternatives (product_al_id,product_id) values( '$product_id','$product_al_id') ";
                $res = $con->query($sql2);
        if ($res) {
            $json = array("status" => true, "msg" => "Product alternative has been assigned Successfully");
            $this->CloseConnection($json);
        } else {
            $json = array("status" => FALSE, "msg" => $con->error);
            $this->CloseConnection($json);
        }  }else {
            $json = array("status" => FALSE, "msg" => $con->error);
            $this->CloseConnection($json);
        }
    }

    public function getAlternative($product_id) {

   
     $con = $this->dbconnect();
   
    // Fetch places from the database 
   // $sql = "SELECT * FROM products where id !='$product_id'"; 
       $sql = "SELECT * FROM product_alternatives left join products on product_alternatives.product_al_id=products.id where product_alternatives.product_id='$product_id'"; 
          $qury1 = $con->query($sql); 
    if ($qury1->num_rows > 0) {
           $result = array();
       
           
                while ($r = $qury1->fetch_assoc()) {
                    extract($r);
                  
                    $result[] = array("id" => $id,  "name" => $name, "description" => $description, "serialNumber" => $serialNumber,"image_name"=> $image_name);
                }
                $json = array("status" => TRUE, "products" => $result);
            } else {
                $json = array("status" => FALSE, "msg" => "no  products  ");
            }
  
                  $this->CloseConnection($json);
    }
     public function get($product_id) {

   
     $con = $this->dbconnect();
   
    // Fetch places from the database 
   // $sql = "SELECT * FROM products where id !='$product_id'"; 
       $sql = "SELECT * FROM products WHERE id NOT IN (SELECT product_alternatives.product_al_id FROM product_alternatives where product_alternatives.product_id ='$product_id') and products.id != '$product_id'";
    $qury1 = $con->query($sql); 
    if ($qury1->num_rows > 0) {
           $result = array();
       
           
                while ($r = $qury1->fetch_assoc()) {
                    extract($r);
                  
                    $result[] = array("id" => $id,  "name" => $name, "description" => $description, "serialNumber" => $serialNumber,"image_name"=> $image_name);
                }
                $json = array("status" => TRUE, "products" => $result);
            } else {
                $json = array("status" => FALSE, "msg" => "no  products  ");
            }
  
                  $this->CloseConnection($json);
    }
     

   public function SearchProductByQr($productQr){
    
   
     $con = $this->dbconnect();
   
    // Fetch places from the database 
    $sql = "SELECT * FROM products where productQr='$productQr'"; 
    
    $qury1 = $con->query($sql); 
    if ($qury1->num_rows > 0) {
         $s = mysqli_fetch_array($qury1);
      
         $product_id=$s['id'];
        $sql = "SELECT * FROM product_alternatives left join products on product_alternatives.product_al_id=products.id where product_alternatives.product_id='$product_id'"; 
        $result = array();
        $qur = $con->query($sql); 
            if ($qur->num_rows > 0) {
                while ($r = $qur->fetch_assoc()) {
                    extract($r);
                  
                    $result[] = array("id" => $id,  "name" => $name, "description" => $description, "serialNumber" => $serialNumber,"image_name"=> $image_name);
                }
                $json = array("status" => TRUE, "products" => $result);
            } else {
                $json = array("status" => FALSE, "msg" => "There were no alternative product registered for this product ");
            }
     }else
         $json = array("status" => FALSE, "msg" => "The product with scanned baracode is not registered in our database ");
            $this->CloseConnection($json);
    }
        
   public function SearchProductBySerial($Serial){
    
   
     $con = $this->dbconnect();
   
    // Fetch places from the database 
    $sql = "SELECT * FROM products where serialNumber='$Serial'"; 
    
    $qury1 = $con->query($sql); 
    if ($qury1->num_rows > 0) {
         $s = mysqli_fetch_array($qury1);
      
         $product_id=$s['id'];
        $sql = "SELECT * FROM product_alternatives left join products on product_alternatives.product_al_id=products.id where product_alternatives.product_id='$product_id'"; 
        $result = array();
        $qur = $con->query($sql); 
            if ($qur->num_rows > 0) {
                while ($r = $qur->fetch_assoc()) {
                    extract($r);
                  
                    $result[] = array("id" => $id,  "name" => $name, "description" => $description, "serialNumber" => $serialNumber,"image_name"=> $image_name);
                }
                $json = array("status" => TRUE, "products" => $result);
            } else {
                $json = array("status" => FALSE, "msg" => "There were no alternative product registered for this product ");
            }
     }else
         $json = array("status" => FALSE, "msg" => "The product with serial '$Serial' is not registered in our database ");
            $this->CloseConnection($json);
    }
    
     public function delete($ProductId,$AlternativeId) {
    
    
            $con = $this->dbconnect();
    
    
            // DELETE a product from the database 
           
           // $qur = $con->query($sql);
    
    
           
               $sql1 = "DELETE  FROM product_alternatives where product_id = '$ProductId' and product_al_id ='$AlternativeId'  ";
                          $sql2 = "DELETE  FROM product_alternatives where product_id = '$AlternativeId' and product_al_id ='$ProductId'  ";
                      
    
                if ($con->query($sql1)) {
      if ($con->query($sql2)) {
                    $json = array("status" => true, "msg" => "The alternative product relation has been deleted successfully");
                } else {
                    $json = array("status" => FALSE, "msg" => "no products found ");
                }} else {
                                     $json = array("status" => FALSE, "msg" => "no products found ");
                                 }
          
            $this->CloseConnection($json);
        }

    }

