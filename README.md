# Projet : CTL Model Checker - M2 Specification et vérification des systèmes (2024-2025)

## Présentation du projet
Ce projet, développé en Java, permet de vérifier des formules CTL sur des automates finis décrits dans un fichier `.dot`. Il a été testé sur Linux Mint 21.1.

## Auteur
- Milha Myriam

## Étapes d'exécution

### 1. Installation de Java
Si Java n'est pas installé sur votre machine, utilisez les commandes suivantes :
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

### 2. Accès au répertoire du projet
Placez-vous dans le répertoire du code du projet :
```bash
cd ctl-model-checker/src/main/java/org/example
```

### 3. Génération des fichiers Java à partir de la grammaire CTL du parser (JavaCC)
Lancez JavaCC pour lire CTLParser.jj et génère les fichiers .java du parser
```bash
java -cp /usr/share/java/javacc.jar org.javacc.parser.Main CTLParser.jj
```

Si ça ne fonctionne pas, remplacez ```/usr/share/java/javacc.jar``` par le chemin donné avec la commande suivante :
```bash
dpkg -L javacc | grep -i jar
```

### 4. Compilation du projet
Compilez les fichiers Java avec la commande suivante :
```bash
javac -d out/production/untitled *.java
```

### 5. Exécution du projet
Lancez le programme avec un automate et une formule CTL. 

#### Vérification d'une seule formule CTL :
```bash
java -cp out/production/untitled Main examples/automate.dot examples/formula.ctl
```

```bash
java -cp out/production/untitled Main examples/ex_sync.dot examples/formula.ctl
```

#### Vérification de plusieurs formules CTL :
```bash
java -cp out/production/untitled Main examples/ex_projet.dot examples/ex_projet.ctl
```

```bash
java -cp out/production/untitled Main examples/example1.dot examples/example1.ctl
```

```bash
java -cp out/production/untitled Main examples/lift.dot examples/lift.ctl
```

```bash
java -cp out/production/untitled Main examples/lift2.dot examples/lift2.ctl
```

```bash
java -cp out/production/untitled Main examples/mutex.dot examples/mutex.ctl
```
