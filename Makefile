CLASSPATH = .:./libs/*

build:
	javac -cp "$(CLASSPATH)" *.java

run:
	LC_NUMERIC=C java -cp "$(CLASSPATH)" Tema1 $(ARGS)

clean:
	rm -f *.class *.txt