package com.neocoretechs.audio;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
/**
 * LinkedBlockingQueue based PCM writer that implements the {@link ProcessAudioBytesInterface} designed
 * to work with {@link AudioCapture} and Java sound API. Defaults to Jack Mic (Realtek(R) Audio)
 * @author Jonathan Groff Copyright (C) NeoCoreTechs 2026 
 */
public class StreamingPCMWriter implements AutoCloseable, ProcessAudioBytesInterface {
    private final int sampleRate;
    private final int channels;
    private byte[] scratchBytes;
    volatile boolean shouldRun = true;
    private final BlockingQueue<byte[]> queue = new LinkedBlockingQueue<>();
    public String captureDevice = "Jack Mic (Realtek(R) Audio)";

    public void put(byte[] data) throws InterruptedException {
        queue.put(data);
    }
    @Override
    public byte[] take() throws InterruptedException {
        return queue.take();
    }
    public StreamingPCMWriter(int sampleRate, int channels) throws Exception {
        this.sampleRate = sampleRate;
        this.channels = channels;
       	AudioCapture cap = new AudioCapture();
    	cap.process(this, captureDevice);
    }
    public StreamingPCMWriter(int sampleRate, int channels, String captureDevice) throws Exception {
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.captureDevice = captureDevice;
       	AudioCapture cap = new AudioCapture();
    	cap.process(this, captureDevice);
    }
    @Override
    public void writeBytes(byte[] pcmBytes, int offset, int length) throws IOException {
        byte[] copy = new byte[length];
        System.arraycopy(  pcmBytes,  offset,  copy,  0,  length);
        try {
            queue.put(copy);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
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
    
    }
    @Override
    public void shouldRun(boolean runit) {
    	shouldRun = runit;
    }
    public static void main(String[] args) throws Exception {
    	//StreamingWavWriter swm = new StreamingWavWriter(new File("audio.wav"), 48000, 2);
    	StreamingPCMWriter swm = new StreamingPCMWriter(16000, 1); // Vosk compatible
    	AudioCapture cap = new AudioCapture();
    	cap.process(swm, "Jack Mic (Realtek(R) Audio)");
    	Thread.sleep(10000); // 10 second capture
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
}
