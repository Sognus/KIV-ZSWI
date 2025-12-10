package zswi.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import zswi.model.Project;

/**
 * Spravce ukladani a nacitani XML
 *
 */
public class JAXBController {

	/**
	 * Ulozeni XML souboru
	 * 
	 * @param file
	 *            soubor
	 * @param project
	 *            projekt
	 * @throws IOException
	 * @throws JAXBException
	 */
	public static void save(File file, Project project) throws IOException, JAXBException {
		// Vytvoreni docasneho souboru (vytvari se, aby pripadna havarie neposkodila
		// stavajici soubor)
		File tempFile = File.createTempFile(UUID.randomUUID().toString(), ".xml");
		// JAXB
		JAXBContext context = JAXBContext.newInstance(Project.class);
		Marshaller m = context.createMarshaller();
		m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
		// Marshalling a ulozeni XML do docasneho souboru
		m.marshal(project, tempFile);
		// Ulozeni do uzivatelem zvoleneho souboru
		Files.copy(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
		// Smazani docasneho souboru
		tempFile.delete();
	}

	/**
	 * Nacteni XML souboru
	 * 
	 * @param inputStream
	 *            soubor
	 * @return projekt
	 * @throws JAXBException
	 */
	public static Project load(InputStream inputStream) throws JAXBException {
		// JAXB
		JAXBContext context = JAXBContext.newInstance(Project.class);
		Unmarshaller um = context.createUnmarshaller();
		// Cteni XML souboru a unmarshalling.
		Project wrapper = (Project) um.unmarshal(inputStream);
		// Vraceni projektu
		return wrapper;
	}

}
