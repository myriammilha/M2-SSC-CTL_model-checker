import java.io.*;
import java.util.*;

public class Main {
	public static void main(String[] args) {
		try {
			if (args.length != 2) {
				System.err.println("Usage: java Main <automate.dot> <formules.ctl>");
				System.out.println("ERREUR");
				return;
			}

			String automateFile = args[0];
			String formulesFile = args[1];

			DotParser dotParser = new DotParser();
			Model model = dotParser.parseFile(automateFile);

			CTLParser ctlParser = new CTLParser(new StringReader(""));
			//System.out.println(model);

			try (BufferedReader reader = new BufferedReader(new FileReader(formulesFile))) {
				String line;
				int formulaNumber = 1;

				while ((line = reader.readLine()) != null) {
					line = line.trim();
					if (line.isEmpty() || line.startsWith("/*")) continue;

					try {
						ctlParser.ReInit(new StringReader(line));


						Formula formula = ctlParser.Formula();
						//System.out.println(formula);
						boolean result = formula.evaluate(model.getInitialState(), model);


						System.out.println("Formule " + formulaNumber + " : " +
								(result ? "VRAI :-)" : "FAUX :-("));

					} catch (Exception e) {
						System.out.println("Formule " + formulaNumber + " : ERREUR");
						System.err.println("Error with formula " + formulaNumber + ": " + e.getMessage());
					}
					formulaNumber++;
				}
			}

		} catch (Exception e) {
			System.err.println("Error: " + e.getMessage());
			System.out.println("ERREUR");
		}
	}
}