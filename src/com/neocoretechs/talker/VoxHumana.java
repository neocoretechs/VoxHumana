package com.neocoretechs.talker;
import java.beans.PropertyVetoException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.speech.AudioException;
import javax.speech.Central;
import javax.speech.EngineException;
import javax.speech.EngineStateError;
import javax.speech.synthesis.Synthesizer;
import javax.speech.synthesis.SynthesizerModeDesc;
import javax.speech.synthesis.SynthesizerProperties;
import javax.speech.synthesis.Voice;
/**
 * Java speech synthesis using the FreeTTS provider. The Kevin16 voice mode is selected by default.
 * @author Jonathan Groff Copyright (C) NeoCoreTechs 2025
 */
public final class VoxHumana {
	  private SynthesizerModeDesc desc;
	  private Synthesizer synthesizer;
	  private Voice voice;
	  private volatile static VoxHumana instance = null;
	  public static VoxHumana getInstance() {
		  if( instance == null ) {
			  try {
				instance = new VoxHumana();
			} catch (EngineException | AudioException | EngineStateError| PropertyVetoException e) {
				e.printStackTrace();
			}
		  }
		  return instance;
	  }
	private VoxHumana() throws EngineException, AudioException, EngineStateError, PropertyVetoException { 
	    // high quality
		init("kevin16");
	}
		  
	public void init(String voiceName)   throws EngineException, AudioException, EngineStateError,  PropertyVetoException  {
		    if (desc == null) {     
		    	System.setProperty("freetts.voices", 
		    	        "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");	      
		      desc = new SynthesizerModeDesc(Locale.US);
		      Central.registerEngineCentral("com.sun.speech.freetts.jsapi.FreeTTSEngineCentral");
		      synthesizer = Central.createSynthesizer(desc);
		      synthesizer.allocate();
		      synthesizer.resume();
		      SynthesizerModeDesc smd = (SynthesizerModeDesc)synthesizer.getEngineModeDesc();
		      Voice[] voices = smd.getVoices();
		      for(Voice v: voices) System.out.println("Voice:"+v);
		      voice = null;
		      for(int i = 0; i < voices.length; i++) {
		        if(voices[i].getName().equals(voiceName)) {
		          voice = voices[i];
		          break;
		        }
		      }
		      if(voice == null)
		    	  throw new EngineException("The requested voice "+voiceName+" is not recognized.");
		      synthesizer.getSynthesizerProperties().setVoice(voice);
		      // get synthesizer properties
		      SynthesizerProperties properties = synthesizer.getSynthesizerProperties();
		      properties.setVolume(1.0f);
		      properties.setPitch(90);
		      properties.setPitchRange(6);
		      properties.setSpeakingRate(130);	           
		    } // end if    
	}

	public void terminate() throws EngineException, EngineStateError {
		    synthesizer.deallocate();
	}
	/**
	 * Emit the audio based on supplied plain text. The   
	 * @param speakText
	 * @throws EngineException
	 * @throws AudioException
	 * @throws IllegalArgumentException
	 * @throws InterruptedException
	 */
	public void doSpeak(String speakText)   throws EngineException, AudioException, IllegalArgumentException,  InterruptedException  {
		      synthesizer.speakPlainText(speakText, null);
		      synthesizer.waitEngineState(Synthesizer.QUEUE_EMPTY);
	}
	
    public static String[] readAllLines(String filePath, String fileName, String commentLineDelim) throws IOException {
    	FileReader fr = new FileReader(filePath + fileName);
        BufferedReader bufferedReader = new BufferedReader(fr);
        List<String> lines = new ArrayList<String>();
        String line = null;
        while ((line = bufferedReader.readLine()) != null) {
        	System.out.println(line);
            if( !line.startsWith(commentLineDelim)) {
            	lines.add(line);
            }
        }
        bufferedReader.close();
        return lines.toArray(new String[lines.size()]);
    }
    
	public static void main (String[]args) throws Exception {
		    VoxHumana su = new VoxHumana();
		    String[] speech = readAllLines(args[0], args[1], ";");
		    for(String s : speech)
		    	su.doSpeak(s);
		    su.terminate();
	}

}
