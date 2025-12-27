#!/bin/bash

BASE="src/main/java/com/bookmyshow/model"

# Movie
cat > $BASE/Movie.java << 'EOF'
package com.bookmyshow.model;

import lombok.Data;
import java.util.List;

@Data
public class Movie {
    private final String id;
    private final String title;
    private final String description;
    private final int durationMinutes;
    private final String language;
    private final List<String> genres;
    private final double rating;
    
    public Movie(String id, String title, String description, int durationMinutes, 
                 String language, List<String> genres, double rating) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.language = language;
        this.genres = genres;
        this.rating = rating;
    }
}
EOF

# User
cat > $BASE/User.java << 'EOF'
package com.bookmyshow.model;

import lombok.Data;

@Data
public class User {
    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    
    public User(String id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
}
EOF

# City
cat > $BASE/City.java << 'EOF'
package com.bookmyshow.model;

import lombok.Data;

@Data
public class City {
    private final String id;
    private final String name;
    private final String state;
    
    public City(String id, String name, String state) {
        this.id = id;
        this.name = name;
        this.state = state;
    }
}
EOF

echo "Created Movie, User, City"
