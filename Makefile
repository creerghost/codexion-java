SRC_DIR := src/main/java
TEST_DIR := src/test/java
OUT_DIR := out/main
TEST_OUT_DIR := out/test
MAIN_CLASS := codexion.Main
JAVAC := javac
JAVA := java
JAVAC_FLAGS := --release 21 -Xlint:all

SOURCES := $(shell find $(SRC_DIR) -name '*.java')
TEST_SOURCES := $(shell find $(TEST_DIR) -name '*.java')

.PHONY: all build run clean re

all: build

build:
	@mkdir -p $(OUT_DIR)
	$(JAVAC) $(JAVAC_FLAGS) -d $(OUT_DIR) $(SOURCES)

run: build
	$(JAVA) -cp $(OUT_DIR) $(MAIN_CLASS) $(ARGS)

clean:
	rm -rf out

re: clean build
