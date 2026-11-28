CREATE TABLE IF NOT EXISTS owners (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    phone TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS apartments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    owner_id INTEGER NOT NULL,
    address TEXT NOT NULL,
    rooms INTEGER NOT NULL,
    price_per_day DECIMAL(10, 2) NOT NULL,
    status TEXT NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES owners(id)
);


CREATE TABLE IF NOT EXISTS contracts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    apartment_id INTEGER NOT NULL,
    client_name TEXT NOT NULL,
    start_date TEXT NOT NULL, -- даты хранятся как текст (ISO-8601), в Java будет в LocalDate
    end_date TEXT NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (apartment_id) REFERENCES apartments(id)
);