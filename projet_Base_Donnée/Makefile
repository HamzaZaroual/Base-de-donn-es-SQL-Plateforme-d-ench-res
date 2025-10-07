# Définir le compilateur Java
JAVAC = javac
JAVA = java

# Répertoires pour le code source et la sortie
SRC_DIR = src
BIN_DIR = bin
LIB_DIR = lib

# Fichiers source Java (automatiquement détectés)
SOURCES = $(wildcard $(SRC_DIR)/*.java)

# Fichiers de classe (basés sur les fichiers sources)
CLASSES = $(patsubst $(SRC_DIR)/%.java, $(BIN_DIR)/%.class, $(SOURCES))

# Fichier JAR Oracle JDBC
ORACLE_JAR = $(LIB_DIR)/ojdbc11.jar

# Commande pour nettoyer les fichiers compilés précédents
clean:
	@echo "Suppression des fichiers .class..."
	rm -rf $(BIN_DIR)/*.class

# Compilation des fichiers Java
$(BIN_DIR)/%.class: $(SRC_DIR)/%.java
	@mkdir -p $(BIN_DIR)  # Crée le répertoire bin s'il n'existe pas
	$(JAVAC) -d $(BIN_DIR) -cp $(ORACLE_JAR):$(SRC_DIR) $<

# Compilation de tous les fichiers
compile: $(CLASSES)
	@echo "Compilation terminée."

# Exécution du programme principal
run: compile
	@echo "Exécution du programme..."
	$(JAVA) -cp $(BIN_DIR):$(ORACLE_JAR) ProjetBD midoui

# Cible par défaut (compilation puis exécution)
all: run
