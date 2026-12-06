# Comptes bancaires — Builder, Singleton et Prototype

Application Java console de gestion de comptes en mémoire. L'organisation reprend celle du [projet de référence](https://github.com/zouharidyaeerrahmane/Activite-6-Design-Pattern), tout en conservant les exemples, les tests et les captures du TP.

Technologies : Java 17, Maven et Jackson. Les patterns sont écrits manuellement, sans Lombok, Spring ni base de données.

## Structure

```text
src/main/java/net/enset/
    Main.java                 Repository, JSON et recherches
    BuilderDemo.java          Construction des comptes
    ConcurrencyDemo.java      Dix Threads sur le même Repository
    PrototypeDemo.java        Clonage profond avec Customer
    builder/
        BankDirector.java
    model/
        BankAccount.java
        AccountType.java
        AccountStatus.java
        Customer.java
    repository/
        AccountRepository.java
        AccountRepositoryImpl.java
    util/
        JsonSerializer.java
    test/                     Tests complémentaires conservés
screenshots/                  Captures réelles du TP
pom.xml
```

## 1. Builder

`BankAccount.AccountBuilder` construit les attributs progressivement. Chaque méthode retourne `this` pour permettre le chaînage ; `build()` retourne le compte. `BankDirector`, maintenant dans le package `builder`, fournit le Builder.

`BuilderDemo` compare le constructeur, les setters et le Builder. Les vérifications des attributs et du chaînage sont conservées.

![Comparaison des trois constructions](screenshots/02-builder/builder-test.png)

## 2. Singleton, Repository et JSON

`AccountRepositoryImpl` utilise une `HashMap` et génère les identifiants automatiquement. Son constructeur est privé : `getInstance()` retourne l'unique instance. Le Lazy Singleton sécurisé existant est conservé.

`Main` génère dix comptes, affiche le JSON avec Jackson, effectue une recherche par identifiant et une recherche multicritère, puis vérifie l'ajout, la modification et la suppression d'un compte. `Optional` représente les recherches sans résultat et `Predicate` permet de combiner les conditions.

![Singleton et données partagées](screenshots/04-singleton/lazy-singleton.png)

![Sérialisation JSON](screenshots/03-json-repository-tests/json-serialization.png)

![Recherches avec Predicate, AND et OR](screenshots/03-json-repository-tests/search-multicriteria.png)

## 3. Accès concurrents

`ConcurrencyDemo` lance dix Threads qui créent chacun dix comptes. `join()` attend leur fin. La synchronisation protège le compteur et la collection.

Avant correction, les exécutions conservées montrent des pertes de comptes et des incohérences dans la `HashMap`.

![Avant synchronisation](screenshots/05-multithreading/concurrent-access-before.png)

Après correction, le test obtient **100 comptes avec 100 identifiants uniques**, et un compteur de 100. Les vingt exécutions précédemment enregistrées ont toutes réussi.

![Après synchronisation](screenshots/05-multithreading/concurrent-access-after.png)

## 4. Prototype

`BankAccount` et `Customer` implémentent `Cloneable`. `PrototypeDemo` utilise `super.clone()` et clone également le client pour rendre les deux comptes indépendants.

Le test initial de clonage superficiel montre que le même client est partagé.

![Clonage superficiel](screenshots/06-prototype/shallow-copy.png)

Avec le clonage profond, modifier le nom du client original en Hassan laisse celui du clone à Mohamed. Le clonage sans client et l'indépendance des identifiants sont aussi vérifiés.

![Clonage profond](screenshots/06-prototype/deep-copy.png)

## Exécution

Avec un JDK 17 ou plus récent et Maven disponibles dans le `PATH`, depuis la racine :

```powershell
mvn -B clean package dependency:copy-dependencies
mvn -q exec:java
mvn -q exec:java '-Dexec.mainClass=net.enset.BuilderDemo'
mvn -q exec:java '-Dexec.mainClass=net.enset.ConcurrencyDemo'
mvn -q exec:java '-Dexec.mainClass=net.enset.PrototypeDemo'
```

`mvn exec:java` lance `Main` par défaut. Les anciens points d'entrée restent disponibles, par exemple :

```powershell
java -cp "target/classes;target/dependency/*" net.enset.test.BuilderTest
```

Les tests sont exécutés dans les méthodes `main`, sans JUnit. Lancer chaque classe dans un processus distinct permet de repartir avec un Singleton vide.

Les captures ci-dessus proviennent des tests déjà réalisés ; elles ne sont pas remplacées par celles du dépôt de référence. Les [24 captures](screenshots/) et les tests complémentaires sont conservés.

Après réorganisation : compilation Maven réussie et 18 scénarios validés.
