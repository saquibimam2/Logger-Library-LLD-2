package main.lld.loggerLibrary.service;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import main.lld.loggerLibrary.enums.LogLevel;
import main.lld.loggerLibrary.enums.SinkType;
import main.lld.loggerLibrary.util.MessageFormatter;
import main.lld.loggerLibrary.util.MessageObject;

public class DatabaseProcessorSink extends LogProcessor {

	public DatabaseProcessorSink(LogProcessor nextLogProcessor, MessagesQueueBroker broker) {
		super(nextLogProcessor, broker);
	}
	
	private SinkType type = SinkType.DATABASE;// Database

	//default accepted levels which can be changed using setter
	public List<LogLevel> acceptedLevels = Arrays.asList( LogLevel.WARN);

	public List<LogLevel> getAcceptedLevels() {
		return acceptedLevels;
	}
	//file->console->databas
	public void setAcceptedLevels(List<LogLevel> acceptedLevels) {
		this.acceptedLevels = acceptedLevels;
	}

	public void log(MessageObject message, boolean isSync) {
		if(isSync) {
			processMessage(message, isSync);
		} else {
			broker.publish(SinkType.DATABASE, message);			
		}
	}

	public void subscribe() throws InterruptedException {
		while(broker.getIsRunning()) {
			MessageObject message = broker.subscribe(SinkType.DATABASE); // database
			if(message==null) continue;
			processMessage(message, false);
		}
	}
	
	@Override
	public void processMessage(MessageObject message, boolean isSync) {
		String msg = message.getMessage();
		LogLevel level = message.getLevel();
		String path = message.getPath();
		Date date = message.getDate();
		String timeFormat = message.getTs_format();
		if(acceptedLevels.contains(level)) {
			//open db connection and push
			// can have a batch processing executer 
		}
		if(!message.getSpecificSinkOnly()) {
			if(isSync) {
				super.logSync(message);							
			} else {
				super.log(message, false);
			}		
		}
	}

	public SinkType getType() {
		return type;
	}

	@Override
	public void setLogLevels(List<LogLevel> levels) {
		setAcceptedLevels(levels);		
	}
}
