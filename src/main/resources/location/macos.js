// Reports this Mac's position from Location Services, one line at a time, in the same form as the Windows
// helper:
//   FIX <latitude> <longitude> <accuracy in metres> <time of the fix, in milliseconds since 1970>
//   DENIED        Location Services is off, or is not allowed for this application
//   WAITING       nothing new; shows only that this helper is still running
// macOS decides whether an application may know the position. Nothing here can override that setting.
// Run with: osascript -l JavaScript
ObjC.import('Foundation');
ObjC.import('CoreLocation');

function say(line) {
    // Writing fails once the application has gone and closed its end, which ends this helper too.
    $.NSFileHandle.fileHandleWithStandardOutput.writeData($(line + '\n').dataUsingEncoding($.NSUTF8StringEncoding));
}

function run() {
    var manager = $.CLLocationManager.alloc.init;
    manager.desiredAccuracy = $.kCLLocationAccuracyBest;
    if (manager.respondsToSelector('requestWhenInUseAuthorization')) { manager.requestWhenInUseAuthorization; }
    manager.startUpdatingLocation;
    var reported = '';
    var asked = Date.now();
    while (true) {
        // Location Services answers through the run loop, so the loop is given a second to work each time.
        $.NSRunLoop.currentRunLoop.runUntilDate($.NSDate.dateWithTimeIntervalSinceNow(1));
        var allowed = $.CLLocationManager.authorizationStatus;
        // 1 is restricted and 2 is denied; 0 means the user has not been asked yet.
        if (!$.CLLocationManager.locationServicesEnabled || allowed === 1 || allowed === 2) {
            say('DENIED');
            break;
        }
        var line = 'WAITING';
        var place = manager.location;
        if (place && !place.isNil()) {
            var at = place.coordinate;
            line = 'FIX ' + at.latitude + ' ' + at.longitude + ' ' + Math.max(0, place.horizontalAccuracy) + ' '
                + Math.round(place.timestamp.timeIntervalSince1970 * 1000);
        }
        if (line === reported) { line = 'WAITING'; } else { reported = line; }
        say(line);
        // A Mac that is not moving gets no new fixes by itself, so a fresh one is asked for now and then.
        if (Date.now() - asked >= 20000) {
            manager.stopUpdatingLocation;
            manager.startUpdatingLocation;
            asked = Date.now();
        }
    }
    manager.stopUpdatingLocation;
}
