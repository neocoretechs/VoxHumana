package com.neocoretechs.audio;

import java.io.IOException;

public interface ProcessAudioBytesInterface {
	public void writeBytes(byte[] pcmBytes, int offset, int length) throws IOException;
	public int getChannels();
	public float getSampleRate();
	public void shouldRun(boolean runit);
	public boolean shouldRun();
	public void close() throws IOException;
	 public byte[] take() throws InterruptedException;
}

