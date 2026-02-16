package com.pi;

import com.pi.entities.Destination;
import com.pi.entities.user;
import com.pi.entity.DestinationService;
import com.pi.entity.userservice;
import com.pi.utils.mydatabase;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Main {
    public static void main(String[] args){
        userservice user = new userservice();
        DestinationService destinationService= new DestinationService();
       // try {
//            //user.ajouter(new user("Douiri","anouerdouiri7050@gmail.com","Anouer"));
//            user.supprimer(1);
//            System.out.println(user.afficher());
//        } catch (SQLException ex) {
//            System.out.println(ex.getMessage());
//        }


        List<Date> dates = new ArrayList<>();
        dates.add(new Date()); // aujourd’hui
        dates.add(new Date(System.currentTimeMillis() + 86400000)); // demain

        // Création de la destination
//        Destination d = new Destination(
//                "Paris",
//                "Voyage romantique à Paris",
//                "Culture",
//                2500.0F,
//                20,
//                7,
//                dates,
//                4.5f
//        );

        // Ajout dans la base
//        destinationService.ajouter(d);
//        System.out.println("destination ajoutée");


//    } catch (SQLException e) {
//        System.out.println(e.getMessage());
   }

}
