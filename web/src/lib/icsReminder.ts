export function downloadDailyJaapIcs(): void {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  const stamp = `${y}${m}${d}`;

  const ics = [
    'BEGIN:VCALENDAR',
    'VERSION:2.0',
    'PRODID:-//Astrolabe//Daily 108 Naam Jaap//EN',
    'CALSCALE:GREGORIAN',
    'METHOD:PUBLISH',
    'BEGIN:VEVENT',
    `UID:astrolabe-jaap-9am-${stamp}@astrolabe.app`,
    `DTSTAMP:${stamp}T033000Z`,
    `DTSTART:${stamp}T090000`,
    `DTEND:${stamp}T091500`,
    'RRULE:FREQ=DAILY',
    'SUMMARY:Astrolab△E · Morning 108 Naam Jaap',
    'DESCRIPTION:Open Astrolabe Web App for your daily Natural-Hand 108 Naam Jaap session.',
    'BEGIN:VALARM',
    'TRIGGER:-PT0M',
    'ACTION:DISPLAY',
    'DESCRIPTION:Morning 108 Naam Jaap Reminder',
    'END:VALARM',
    'END:VEVENT',
    'BEGIN:VEVENT',
    `UID:astrolabe-jaap-7pm-${stamp}@astrolabe.app`,
    `DTSTAMP:${stamp}T133000Z`,
    `DTSTART:${stamp}T190000`,
    `DTEND:${stamp}T191500`,
    'RRULE:FREQ=DAILY',
    'SUMMARY:Astrolab△E · Evening 108 Naam Jaap',
    'DESCRIPTION:Open Astrolabe Web App for your evening Natural-Hand 108 Naam Jaap session.',
    'BEGIN:VALARM',
    'TRIGGER:-PT0M',
    'ACTION:DISPLAY',
    'DESCRIPTION:Evening 108 Naam Jaap Reminder',
    'END:VALARM',
    'END:VEVENT',
    'END:VCALENDAR',
  ].join('\r\n');

  const blob = new Blob([ics], { type: 'text/calendar;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = 'astrolabe-daily-jaap-reminders.ics';
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

export async function requestJaapNotificationPermission(): Promise<'granted' | 'denied' | 'unsupported'> {
  if (typeof window === 'undefined' || !('Notification' in window)) return 'unsupported';
  const result = await Notification.requestPermission();
  if (result === 'granted') {
    new Notification('Astrolab△E · Daily Jaap Enabled', {
      body: 'Add this .ics reminder to iPhone Calendar for reliable 9:00 AM & 7:00 PM alerts.',
      icon: '/images/app-icon.jpg',
    });
    return 'granted';
  }
  return 'denied';
}
