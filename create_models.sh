#!/bin/bash

BASE="src/main/java/com/bookmyshow/model"

# SeatStatus
cat > $BASE/SeatStatus.java << 'EOF'
package com.bookmyshow.model;

public enum SeatStatus {
    AVAILABLE,
    LOCKED,      // Temporarily locked during booking process
    BOOKED       // Confirmed booking
}
EOF

# BookingStatus
cat > $BASE/BookingStatus.java << 'EOF'
package com.bookmyshow.model;

public enum BookingStatus {
    PENDING,     // Seats locked, waiting for payment
    CONFIRMED,   // Payment successful
    CANCELLED,   // User cancelled
    EXPIRED      // Lock timeout expired
}
EOF

# PaymentStatus
cat > $BASE/PaymentStatus.java << 'EOF'
package com.bookmyshow.model;

public enum PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED,
    REFUNDED
}
EOF

# PaymentMethod
cat > $BASE/PaymentMethod.java << 'EOF'
package com.bookmyshow.model;

public enum PaymentMethod {
    CREDIT_CARD,
    DEBIT_CARD,
    UPI,
    NET_BANKING,
    WALLET
}
EOF

echo "Created enum files"
