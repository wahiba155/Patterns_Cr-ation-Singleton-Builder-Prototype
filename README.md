# Comptes bancaires : Builder, Singleton et Prototype – Java

Ce projet est une application Java console de gestion de comptes bancaires en mémoire. Il met en pratique trois patrons de conception : **Builder**, **Singleton** et **Prototype**, ainsi que la gestion des accès concurrents avec des `Thread`.

Les patterns sont écrits manuellement, sans Lombok, Spring ni base de données.

## Sommaire

- [Objectif du projet](#objectif-du-projet)
- [Technologies et prérequis](#technologies-et-prérequis)
- [Organisation du projet](#organisation-du-projet)
- [1. Builder](#1-builder)
- [2. Singleton, Repository et JSON](#2-singleton-repository-et-json)
- [3. Accès concurrents](#3-accès-concurrents)
- [4. Prototype](#4-prototype)
- [Lancer le projet](#lancer-le-projet)

---

## Objectif du projet

L'objectif est de montrer, sur un même exemple de comptes bancaires, comment :

1. construire des objets complexes étape par étape (**Builder**) ;
2. garantir une instance unique d'un dépôt de données partagé (**Singleton**) ;
3. protéger ce dépôt contre les accès concurrents ;
4. copier un objet, y compris les objets qu'il contient (**Prototype**).

## Technologies et prérequis

- **Java 17** ou plus récent
- **Maven** pour la configuration du projet
- **Jackson** pour la sérialisation JSON
- Un IDE Java, par exemple IntelliJ IDEA, ou un terminal avec le JDK et Maven installés

## Organisation du projet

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
    test/                     Tests complémentaires
screenshots/                  Captures des tests
pom.xml
```

## 1. Builder

Le pattern **Builder** sépare la construction d'un objet complexe de sa représentation : on renseigne les attributs un par un, puis on récupère l'objet final.

`BankAccount.AccountBuilder` construit les attributs progressivement. Chaque méthode retourne `this` pour permettre le chaînage, et `build()` retourne le compte. `BankDirector`, dans le package `builder`, fournit le Builder.

`BuilderDemo` compare trois façons de construire un compte : le constructeur, les setters et le Builder.

![Comparaison des trois constructions](screenshots/02-builder/builder-test.png)

## 2. Singleton, Repository et JSON

Le pattern **Singleton** garantit qu'une classe n'a qu'une seule instance, accessible globalement.

`AccountRepositoryImpl` stocke les comptes dans une `HashMap` et génère les identifiants automatiquement. Son constructeur est privé : `getInstance()` retourne l'unique instance (Lazy Singleton sécurisé).

`Main` :

1. génère dix comptes ;
2. affiche le JSON avec Jackson ;
3. effectue une recherche par identifiant, puis une recherche multicritère ;
4. vérifie l'ajout, la modification et la suppression d'un compte.

`Optional` représente les recherches sans résultat, et `Predicate` permet de combiner les conditions (AND, OR).

![Singleton et données partagées](screenshots/04-singleton/lazy-singleton.png)

![Sérialisation JSON](screenshots/03-json-repository-tests/json-serialization.png)

![Recherches avec Predicate, AND et OR](screenshots/03-json-repository-tests/search-multicriteria.png)

## 3. Accès concurrents

`ConcurrencyDemo` lance dix `Thread` qui créent chacun dix comptes sur le même Repository. `join()` attend leur fin. La synchronisation protège le compteur d'identifiants et la collection.

**Avant la synchronisation :** des comptes sont perdus et la `HashMap` devient incohérente.

![Avant synchronisation](screenshots/05-multithreading/concurrent-access-before.png)

**Après la synchronisation :** le test obtient **100 comptes avec 100 identifiants uniques**, et un compteur de 100.

![Après synchronisation](screenshots/05-multithreading/concurrent-access-after.png)

## 4. Prototype

Le pattern **Prototype** crée de nouveaux objets en copiant un objet existant.

`BankAccount` et `Customer` implémentent `Cloneable`. `PrototypeDemo` utilise `super.clone()` et clone également le client afin que les deux comptes soient indépendants.

**Clonage superficiel :** le même client est partagé entre l'original et le clone.

![Clonage superficiel](screenshots/06-prototype/shallow-copy.png)

**Clonage profond :** modifier le nom du client original en `Hassan` laisse celui du clone à `Mohamed`. Le clonage sans client et l'indépendance des identifiants sont aussi vérifiés.

![Clonage profond](screenshots/06-prototype/deep-copy.png)

## Lancer le projet

Avec un JDK 17 ou plus récent et Maven dans le `PATH`, depuis la racine du projet :

```powershell
mvn -B clean package dependency:copy-dependencies
mvn -q exec:java
mvn -q exec:java '-Dexec.mainClass=net.enset.BuilderDemo'
mvn -q exec:java '-Dexec.mainClass=net.enset.ConcurrencyDemo'
mvn -q exec:java '-Dexec.mainClass=net.enset.PrototypeDemo'
```

`mvn exec:java` lance `Main` par défaut. Les tests complémentaires se lancent directement, par exemple :

```powershell
java -cp "target/classes;target/dependency/*" net.enset.test.BuilderTest
```

Les tests sont exécutés dans les méthodes `main`, sans JUnit. Lancer chaque classe dans un processus distinct permet de repartir avec un Singleton vide.

---

## Auteur

**Wahiba Moussaoui**

- GitHub : [wahiba155](https://github.com/wahiba155)