package com.neocoretechs.audio;

import java.io.IOException;
/**
 * Interface supporting the {@link StreamingPCMWriter} and {@link StreamingWavWriter} classes to supply source
 * to the Java sound API classes set up in {@link AudioCapture}.
 * @author Jonathan Groff Copyright(C) NeoCoreTechs 2026
 */
public interface ProcessAudioBytesInterface {
	public void writeBytes(byte[] pcmBytes, int offset, int length) throws IOException;
	public int getChannels();
	public float getSampleRate();
	public void shouldRun(boolean runit);
	public boolean shouldRun();
	public void close() throws IOException;
	 public byte[] take() throws InterruptedException;
}

