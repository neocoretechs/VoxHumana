package org.vosk.demo;

//import java.io.FileInputStream;
//import java.io.BufferedInputStream;
//import java.io.InputStream;

//import javax.sound.sampled.AudioFormat;
//import javax.sound.sampled.AudioInputStream;
//import javax.sound.sampled.AudioSystem;

import org.vosk.LogLevel;
import org.vosk.Recognizer;

import com.neocoretechs.audio.StreamingPCMWriter;

import org.vosk.LibVosk;
import org.vosk.Model;

public class DecoderDemo {

	public static void main(String[] argv) throws Exception {
		LibVosk.setLogLevel(LogLevel.DEBUG);


		try (Model model = new Model("model");
			     StreamingPCMWriter writer = new StreamingPCMWriter(16000, 1);
			     Recognizer recognizer = new Recognizer(model, 16000)) {

			    while (writer.shouldRun()) {

			        byte[] audio = writer.take();

			        if (recognizer.acceptWaveForm(
			                audio,
			                audio.length)) {

			            System.out.println(
			                    recognizer.getResult());
			        }
			    }

			    System.out.println(
			            recognizer.getFinalResult());
			}
	}
}
