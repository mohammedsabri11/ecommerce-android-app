<?php

class Product extends DAL {

    public function insert(ProductModel $productMode) {

        $con = $this->dbconnect();
        $sql = "SELECT * FROM products where serialNumber = ". $productMode->getSerialNumber();
        $s=TRUE;
        $qur = $con->query($sql);
        if ($qur->num_rows > 0) {
              $json = array("status" => FALSE, "msg" => "product serialNumber already registered");
            $this->CloseConnection($json);
            $s= FALSE;   
            return ;
        }
        $sql = "SELECT * FROM products where productQr = ". $productMode->getProductQr();

        $qur = $con->query($sql);
        if ($qur->num_rows > 0) {
             $json = array("status" => FALSE, "msg" => "product BarCode already registered");
            $this->CloseConnection($json);
              $s= FALSE;  
            return ;
        }
        if ($s) {
            
       
        $sql = "INSERT INTO products (name,description,serialNumber,image_name,productQr) values(  '" . $productMode->getName() . "','" . $productMode->getDescription() . "','" . $productMode->getSerialNumber() . "','" . $productMode->getImageName()    . "','" . $productMode->getProductQr()  . "')";
        $res = $con->query($sql);
        if ($res) {
            $json = array("status" => true, "msg" => "Product has been added Successfully");
            $this->CloseConnection($json);
        } else {
            $json = array("status" => FALSE, "msg" => $con->error);
            $this->CloseConnection($json);
        } }
    }

    public function update(ProductModel $productmodel) {

        $con = $this->dbconnect();
        $sql = "Update products Set name='" . $productmodel->getSiteName() . "', description='" . $productmodel->getDescription() . "',serialNumber= '" . $productmodel->getSerialNumber() . "',image_name= '" . $productmodel->getImageName() . "'  where id='" . $productmodel->getId() . "'";
        $res = $con->query($sql);
        if ($res) {
            $json = array("status" => true, "msg" => " Product has been updated Successfull");
            $this->CloseConnection($json);
        } else {
            $json = array("status" => FALSE, "msg" => $con->error);
            $this->CloseConnection($json);
        }
    }

    public function delete($ID) {


        $con = $this->dbconnect();


        // DELETE a product from the database 
        $sql = "SELECT * FROM products where id = '$ID' ";

        $qur = $con->query($sql);


        if ($qur->num_rows > 0) {
            $sql = "delete FROM products WHERE id = '$ID' ";

            if ($con->query($sql)) {

                $json = array("status" => true, "msg" => "The products has been deleted successfully");
            } else {
                $json = array("status" => FALSE, "msg" => "no products found ");
            }
        } else
            $json = array("status" => FALSE, "msg" => "no products found ");
        $this->CloseConnection($json);
    }

    public function loadProducts() {


        $con = $this->dbconnect();

        // Fetch places from the database 
        $sql = "SELECT * FROM products ";

        $qur = $con->query($sql);

        $result = array();
        if ($qur->num_rows > 0) {
            while ($r = $qur->fetch_assoc()) {
                extract($r);

                $result[] = array("id" => $id, "name" => $name, "description" => $description, "serialNumber" => $serialNumber, "image_name" => $image_name);
            }
            $json = array("status" => TRUE, "products" => $result);
        } else {
            $json = array("status" => FALSE, "msg" => "no products found ");
        }
        $this->CloseConnection($json);
    }

}
