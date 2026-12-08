package com.neocoretechs.audio;

import java.io.IOException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;

/**
 * AudioCapture class for Java sound API that sets up AudioFormat, DataLine and Mixer. Takes an
 * implementation of {@link ProcessAudioBytesInterface} that is implemented by {@link StreamingPCMWriter} and {@link StreamingWavWriter}.
 * @author Jonathan Groff Copyright (C) NeoCoreTechs 2026
 */
public class AudioCapture implements Runnable {
    TargetDataLine line = null;
    ProcessAudioBytesInterface pabi = null;
    public void process(ProcessAudioBytesInterface pabi,String device) throws Exception {
    	this.pabi = pabi;
        AudioFormat format = new AudioFormat(pabi.getSampleRate(), 16, pabi.getChannels(), true, false); // sample rate kHz, 16-bit, stereo or mono, signed, little-endian
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        for (Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
        	System.out.println(mixerInfo.getName()+" - "+mixerInfo.getDescription());
        }
        for (Mixer.Info mixerInfo : AudioSystem.getMixerInfo()) {
        	//if (mixerInfo.getName().contains("C930e") || mixerInfo.getDescription().contains("C930e")) {
            if (mixerInfo.getName().equals(device) ) {//|| mixerInfo.getDescription().contains(device)) {
                Mixer mixer = AudioSystem.getMixer(mixerInfo);
                if (mixer.isLineSupported(info)) {
                    line = (TargetDataLine) mixer.getLine(info);
                    break;
                }
            }
        }
        if (line == null) {   	
            throw new IllegalStateException(device+" audio capture line not found");
        }
        line.open(format, 8192); // 8KB internal ring buffer
		SynchronizedThreadManager.getInstance().init(new String[]{"AUDIOCAPTURE"});
		SynchronizedThreadManager.getInstance().spin(this,"AUDIOCAPTURE");
    }
    @Override
    public void run() {
        line.start();
        // Pre-allocate buffer for zero-allocation capture loop
        byte[] buffer = new byte[4096]; 
        while (pabi.shouldRun()) {
            int bytesRead = line.read(buffer, 0, buffer.length);
            if (bytesRead > 0) {
                try {
					pabi.writeBytes(buffer, 0, bytesRead);
				} catch (IOException e) {
					throw new RuntimeException(e);
				}
            }
        }  
    }
  
}



