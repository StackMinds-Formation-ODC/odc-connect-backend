# Couches User, UserRole et Recruiter

- Ajout des DTO, mappers, repositories, services et contrôleurs, au style du projet de référence TaskBoard
  (à la demande : classes Lombok et `id` exposé, contrairement aux conventions `record` / `publicId`).
- `UserModel copy.java` a remplacé `UserModel.java` (deux déclarations de la même classe).
- Bean `PasswordEncoder` (BCrypt) ajouté à `SecurityConfig`.
- Vérifié uniquement par contrôle de types avec bibliothèques simulées : ni build Maven ni test d'exécution.
- Reste à faire : migrations Flyway, contrôle d'accès par rôle, couche Role (`UserRoleService` utilise `EntityManager`).
