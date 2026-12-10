package com.neocoretechs.audio;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
/**
 * LinkedBlockingQueue based PCM writer that implements the {@link ProcessAudioBytesInterface} designed
 * to work with {@link AudioCapture}. Defaults to Jack Mic (Realtek(R) Audio) and writes
 * a WAV file from the PCM data based on a header generated at close method invocation.
 * @author Jonathan Groff Copyright (C) NeoCoreTechs 2026 
 */
public class StreamingWavReader implements AutoCloseable, Runnable, ProcessAudioBytesInterface {
    private RandomAccessFile raf;
    private final int sampleRate;
    private final int channels;
    private int totalDataBytes = 0;
    private byte[] scratchBytes;
    volatile boolean shouldRun = true;
    private final BlockingQueue<byte[]> queue = new LinkedBlockingQueue<>();

    public StreamingWavReader(File file, int sampleRate, int channels) throws IOException {
        this.sampleRate = sampleRate;
        this.channels = channels;
        try {
        	this.raf = new RandomAccessFile(file, "r");
        } catch(FileNotFoundException fnf) {
        	System.out.println("the specified file "+file+" was not found.");
        	shouldRun = false;
        	return;
        }
		System.out.println("Begin file read...");
        this.raf.seek(44);// skip 44-byte placeholder header
		SynchronizedThreadManager.getInstance().init(new String[]{"AUDIOCAPTURE"});
		SynchronizedThreadManager.getInstance().spin(this,"AUDIOCAPTURE");
    }
   
    @Override
    public void run() {
    	try {
    		readBytes();
    	} catch (IOException e) {
    		e.printStackTrace();
    		return;
    	}
    	System.out.println("Read "+totalDataBytes+" bytes...");
    	while(shouldRun && !queue.isEmpty()) {
    		try {
    			Thread.sleep(100);
    		} catch (InterruptedException e) {
    			break;
    		}
    	}
    }
    @Override
    // Write raw S16_LE byte buffer directly from TargetDataLine.read()
    public void writeBytes(byte[] pcmBytes, int offset, int length) throws IOException {
        byte[] copy = new byte[length];
        totalDataBytes += length;
        System.arraycopy(  pcmBytes,  offset,  copy,  0,  length);
        try {
            queue.put(copy);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void readBytes() throws IOException {
        long siz = this.raf.length();
        byte[] buf = new byte[4096];
        while(totalDataBytes < siz) {
        	int length = raf.read(buf);
        	if(length == -1)
        		break;
        	writeBytes(buf, 0, length);
        }
    }
    
    // Write converted mono/stereo short[] buffer
    public void writeShorts(short[] samples, int count) throws IOException {
        int byteLen = count * 2;
        if (scratchBytes == null || scratchBytes.length < byteLen) {
            scratchBytes = new byte[byteLen];
        }
        for (int i = 0; i < count; i++) {
            scratchBytes[i * 2] = (byte) (samples[i] & 0xFF);
            scratchBytes[i * 2 + 1] = (byte) ((samples[i] >>> 8) & 0xFF);
        }
        writeBytes(scratchBytes, 0, byteLen);
    }

    @Override
    public void close() throws IOException {
        if(raf != null)
        	raf.close();
    }
    @Override
    public void shouldRun(boolean runit) {
    	shouldRun = runit;
    }
    public static void main(String[] args) throws Exception {
    	StreamingWavReader swm = new StreamingWavReader(new File("audio.wav"), 16000, 1); // Vosk compatible
    	swm.shouldRun(false);
    	swm.close();
    	System.out.println("Capture complete...");
    }
	@Override
	public int getChannels() {
		return channels;
	}
	@Override
	public float getSampleRate() {
		return sampleRate;
	}
	@Override
	public boolean shouldRun() {
		return shouldRun;
	}
	public void put(byte[] data) throws InterruptedException {
	        queue.put(data);
	}
	@Override
	public byte[] take() throws InterruptedException {
	      return queue.take();
	}
	
}
