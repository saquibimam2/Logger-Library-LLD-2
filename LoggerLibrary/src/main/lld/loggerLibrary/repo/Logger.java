package main.lld.loggerLibrary.repo;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import main.lld.loggerLibrary.enums.LogLevel;
import main.lld.loggerLibrary.service.ConsoleProcessorSink;
import main.lld.loggerLibrary.service.FileProcessorSink;
import main.lld.loggerLibrary.service.LogProcessor;
import main.lld.loggerLibrary.service.MessagesQueueBroker;
import main.lld.loggerLibrary.util.LevelHelper;
import main.lld.loggerLibrary.util.MessageObject;
import main.lld.loggerLibrary.util.SinkHelper;

public class Logger {

	MessagesQueueBroker broker = null;
	LogProcessor fileProcessor = null;
	LogProcessor consoleProcessor = null;
	LogProcessor parent;
	public ExecutorService EXECUTOR = null;

	public Logger() {
		broker = new MessagesQueueBroker();
		consoleProcessor = new ConsoleProcessorSink(null, broker);
		fileProcessor = new FileProcessorSink(consoleProcessor, broker);
		parent = fileProcessor;
		EXECUTOR = Executors.newFixedThreadPool(2);// number of sink
		EXECUTOR.execute(() -> {
				try {
					fileProcessor.subscribe();
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
		});

		EXECUTOR.execute(() -> {
			try {
				consoleProcessor.subscribe();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		});
	}

	public LogProcessor getFileProcessorFromName(String processor) {
		return SinkHelper.convertStringToSink(processor, this);
	}

	public LogProcessor getFileProcessor() {
		return fileProcessor;
	}

	public void setFileProcessor(LogProcessor fileProcessor) {
		this.fileProcessor = fileProcessor;
	}

	public LogProcessor getConsoleProcessor() {
		return consoleProcessor;
	}

	public void setConsoleProcessor(LogProcessor consoleProcessor) {
		this.consoleProcessor = consoleProcessor;
	}

	public void defineSinkPriority(Map<Integer, String> priorityToSinkProcessor) {
		LogProcessor previousProcessor = null;
		for (Entry<Integer, String> entry : priorityToSinkProcessor.entrySet()) {
			LogProcessor currentProcessor = getFileProcessorFromName(entry.getValue());
			if (previousProcessor != null) {
				previousProcessor.setNextProcessor(currentProcessor);
				currentProcessor.setNextProcessor(null);
			} else {
				this.parent = currentProcessor;
			}
			previousProcessor = currentProcessor;
		}
	}

	public void setSinkLevels(String sink, List<LogLevel> levels) {
		SinkHelper.convertStringToSink(sink, this).setLogLevels(levels);
	}

	public void log(String msg, String level, LogProcessor sink, String tsFormat, String sinkLocation, boolean isSync) {
		MessageObject message = new MessageObject(msg, LevelHelper.convertStringToLevel(level), new Date(),
				sinkLocation, tsFormat, true);
		sink.log(message, isSync);
	}

	public void log(String msg, String level, String sink, String tsFormat, String sinkLocation, boolean isSync) {
		log(msg, level, getFileProcessorFromName(sink), tsFormat, sinkLocation, isSync);
	}

	public void log(String msg, String level, String tsFormat, String path, boolean isSync) {
		MessageObject message = new MessageObject(msg, LevelHelper.convertStringToLevel(level), new Date(), path,
				tsFormat, false);
		parent.log(message, isSync);
	}

	public void log(String msg, String level, String tsFormat, boolean isSync) {
		log(msg, level, tsFormat, null, isSync);
	}

	public void stopBroker() {
		broker.stop();
		EXECUTOR.shutdown();
	}

}
