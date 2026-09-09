package com.example.biasTalk.application.service.commandService;

import com.example.biasTalk.application.service.commandDto.EventEntryCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventEntryCommandService {

	public int applyEventEntry(EventEntryCommand eventEntryCommand) {
		return 1;
	}

}
