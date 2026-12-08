package com.neocoretechs.audio;

import java.io.File;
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
public class StreamingWavWriter implements AutoCloseable, ProcessAudioBytesInterface {
    private final RandomAccessFile raf;
    private final int sampleRate;
    private final int channels;
    private int totalDataBytes = 0;
    private byte[] scratchBytes;
    volatile boolean shouldRun = true;
    private final BlockingQueue<byte[]> queue = new LinkedBlockingQueue<>();
    public String captureDevice = "Jack Mic (Realtek(R) Audio)";

    public StreamingWavWriter(File file, int sampleRate, int channels) throws IOException {
        this.sampleRate = sampleRate;
        this.channels = channels;
     	AudioCapture cap = new AudioCapture();
    	try {
			cap.process(this, captureDevice);
		} catch (Exception e) {
			throw new IOException(e);
		}
        this.raf = new RandomAccessFile(file, "rw");
        this.raf.setLength(0);
        writeHeader(0); // Write 44-byte placeholder header
    }
    public StreamingWavWriter(File file, int sampleRate, int channels, String captureDevice) throws IOException {
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.captureDevice = captureDevice;
     	AudioCapture cap = new AudioCapture();
    	try {
			cap.process(this, captureDevice);
		} catch (Exception e) {
			throw new IOException(e);
		}
        this.raf = new RandomAccessFile(file, "rw");
        this.raf.setLength(0);
        writeHeader(0); // Write 44-byte placeholder header
    }
    @Override
    // Write raw S16_LE byte buffer directly from TargetDataLine.read()
    public void writeBytes(byte[] pcmBytes, int offset, int length) throws IOException {
        byte[] copy = new byte[length];
        raf.write(pcmBytes, offset, length);
        totalDataBytes += length;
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
        raf.seek(0);
        writeHeader(totalDataBytes); // Patch final sizes into header
        raf.close();
    }

    private void writeHeader(int dataSize) throws IOException {
        ByteBuffer header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        int byteRate = sampleRate * channels * 2;
        short blockAlign = (short) (channels * 2);

        header.put("RIFF".getBytes());
        header.putInt(36 + dataSize);           // ChunkSize
        header.put("WAVE".getBytes());
        header.put("fmt ".getBytes());
        header.putInt(16);                      // Subchunk1Size (16 for PCM)
        header.putShort((short) 1);             // AudioFormat (1 = Linear PCM)
        header.putShort((short) channels);      // NumChannels
        header.putInt(sampleRate);              // SampleRate
        header.putInt(byteRate);                // ByteRate
        header.putShort(blockAlign);            // BlockAlign
        header.putShort((short) 16);            // BitsPerSample
        header.put("data".getBytes());
        header.putInt(dataSize);                // Subchunk2Size

        raf.write(header.array());
    }
    public void shouldRun(boolean runit) {
    	shouldRun = runit;
    }
    public static void main(String[] args) throws Exception {
    	//StreamingWavWriter swm = new StreamingWavWriter(new File("audio.wav"), 48000, 2);
    	StreamingWavWriter swm = new StreamingWavWriter(new File("audio.wav"), 16000, 1); // Vosk compatible
    	//AudioCapture cap = new AudioCapture();
    	//cap.process(swm, "Jack Mic (Realtek(R) Audio)");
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
	public void put(byte[] data) throws InterruptedException {
	        queue.put(data);
	}
	@Override
	public byte[] take() throws InterruptedException {
	      return queue.take();
	}
}
