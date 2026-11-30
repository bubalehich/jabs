INSERT INTO users (email, password)
VALUES ('info@example.com', '{bcrypt}$2a$10$an0eiHqbim5t4oTVLQz9RuV6LBaR/fOzE/cpfzXgu/v.ThkcGnflO'),
       ('admin@example.com', '{bcrypt}$2a$10$C5JDhTZ2mbYYnG7ilEIcCOfaEjV3SBbiDCInRImenS2w/GneB3Age'),
       ('super@example.com', '{bcrypt}$2a$10$2XXhQam.tXbX4e1Ztcaar.PvIlO2TR2UpY88DREjXFmmw.kbXm43K');

INSERT INTO user_permissions (user_id, permission)
SELECT id, permission
FROM users
         JOIN (VALUES ('info@example.com', 'VIEW_INFO'),
                      ('admin@example.com', 'VIEW_ADMIN'),
                      ('super@example.com', 'VIEW_INFO'),
                      ('super@example.com', 'VIEW_ADMIN')) AS grants (email, permission) USING (email);
