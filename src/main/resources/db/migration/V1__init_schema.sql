BEGIN;
CREATE TABLE users
(
    id       SERIAL PRIMARY KEY,
    name     VARCHAR(255)        NOT NULL,
    email    VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255)        NOT NULL
);

CREATE TABLE ingredients
(
    id           SERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    category     VARCHAR(100),
    default_unit VARCHAR(50)  NOT NULL
);

CREATE TABLE recipes
(
    id                SERIAL PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    description       TEXT,
    instructions      TEXT,
    prep_time_seconds INT          NOT NULL,
    cook_time_seconds INT          NOT NULL,
    servings          INT          NOT NULL
);

CREATE TABLE pantry_items
(
    id              SERIAL PRIMARY KEY,
    user_id         INT         NOT NULL,
    ingredient_id   INT         NOT NULL,
    amount          FLOAT       NOT NULL,
    unit            VARCHAR(50) NOT NULL,
    expiration_date DATE,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients (id) ON DELETE RESTRICT
);

CREATE TABLE recipe_ingredients
(
    id            SERIAL PRIMARY KEY,
    recipe_id     INT         NOT NULL,
    ingredient_id INT         NOT NULL,
    amount        FLOAT       NOT NULL,
    unit          VARCHAR(50) NOT NULL,
    optional      BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (recipe_id) REFERENCES recipes (id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients (id) ON DELETE RESTRICT
);

CREATE TABLE favorites
(
    id        SERIAL PRIMARY KEY,
    user_id   INT NOT NULL,
    recipe_id INT NOT NULL,
    added_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (recipe_id) REFERENCES recipes (id) ON DELETE CASCADE,
    UNIQUE (user_id, recipe_id)
);
COMMIT;
