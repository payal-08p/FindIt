package com.findit.backend.config;

import com.findit.backend.model.Product;
import com.findit.backend.model.ProductSource;
import com.findit.backend.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class DataLoader implements CommandLineRunner {


    private final ProductRepository productRepository;


    public DataLoader(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    @Override
    public void run(String... args) throws Exception {
        productRepository.deleteAll();

        Product iphone = new Product(
                null,
                "iPhone 15",
                "Apple",
                "Mobile",
                0,
                "iphone15.jpg",
                "Apple iPhone 15 128GB",

                List.of(
                        new ProductSource(
                                "Amazon",
                                69999,
                                4.5,
                                "https://amazon.com"
                        ),

                        new ProductSource(
                                "Flipkart",
                                67999,
                                4.4,
                                "https://flipkart.com"
                        ),

                        new ProductSource(
                                "Meesho",
                                71000,
                                4.2,
                                "https://meesho.com"
                        )
                )
        );


        Product samsung = new Product(
                null,
                "Samsung Galaxy S25",
                "Samsung",
                "Mobile",
                0,
                "s25.jpg",
                "Samsung Galaxy S25",

                List.of(
                        new ProductSource(
                                "Amazon",
                                79999,
                                4.6,
                                "https://amazon.com"
                        ),

                        new ProductSource(
                                "Flipkart",
                                78999,
                                4.5,
                                "https://flipkart.com"
                        )
                )
        );


        Product sony = new Product(
                null,
                "Sony WH-1000XM5",
                "Sony",
                "Headphones",
                0,
                "sony.jpg",
                "Noise Cancelling Headphones",

                List.of(
                        new ProductSource(
                                "Amazon",
                                29999,
                                4.7,
                                "https://amazon.com"
                        ),

                        new ProductSource(
                                "Flipkart",
                                30999,
                                4.6,
                                "https://flipkart.com"
                        )
                )
        );


        Product dell = new Product(
                null,
                "Dell XPS 15",
                "Dell",
                "Laptop",
                0,
                "dell.jpg",
                "Dell XPS 15 Laptop",

                List.of(
                        new ProductSource(
                                "Amazon",
                                119999,
                                4.4,
                                "https://amazon.com"
                        ),

                        new ProductSource(
                                "Flipkart",
                                121999,
                                4.3,
                                "https://flipkart.com"
                        )
                )
        );


        productRepository.save(iphone);
        productRepository.save(samsung);
        productRepository.save(sony);
        productRepository.save(dell);


        System.out.println("Products Added Successfully");
    }
}