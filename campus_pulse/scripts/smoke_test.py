#!/usr/bin/env python3
"""Exercise real HTTP endpoints against a running seeded local Campus Pulse app."""
import json, os, sys, uuid
from datetime import datetime, timedelta
from urllib.request import Request, urlopen
from urllib.error import HTTPError

BASE = os.getenv('CAMPUS_URL', 'https://campus-pulse-production-e5031e7e.up.railway.app/').rstrip('/')
PASSWORD = 'CampusPulse2026!'

def call(path, method='GET', data=None, token=None, expected=(200, 201, 204), raw=False):
    headers = {'Accept': '*/*'}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    payload = None
    if data is not None:
        headers['Content-Type'] = 'application/json'
        payload = json.dumps(data).encode()
    try:
        with urlopen(Request(BASE + path, data=payload, headers=headers, method=method), timeout=15) as r:
            status, body = r.status, r.read()
    except HTTPError as e:
        status, body = e.code, e.read()
    print(f'[{method}] {path} returned HTTP {status}; expected {expected}')
    assert status in expected, f'{method} {path}: HTTP {status}, {body[:500]!r}'
    if raw:
        return body
    try:
        return json.loads(body)
    except (ValueError, UnicodeError):
        return body.decode(errors='replace')

def login(role, expected_role):
    print(f'Logging in as {role}; verifying role {expected_role}')
    token = call('/api/users/login', 'POST', {'email': role + '@campuspulse.test', 'password': PASSWORD})
    assert len(token.split('.')) == 3
    assert call('/api/users/me', token=token)['role'] == expected_role
    print(f'Login and role verification passed for {role}')
    return token

def main():
    print(f'Starting smoke test against {BASE}')
    print('Checking landing page and authentication boundary...')
    assert b'Campus Pulse' in call('/', raw=True)
    call('/api/users/me', expected=(401, 403))
    call('/api/users/me', token='invalid', expected=(401, 403))
    print('PASS landing page and authentication boundary')
    student = login('student', 'STUDENT')
    club = login('club', 'CLUB_LEADER')
    admin = login('admin', 'STUDENT_ACTIVITIES_ADMIN')
    career = login('career', 'CAREER_STAFF')
    print('PASS all four role logins')
    suffix = uuid.uuid4().hex[:8]
    print(f'Using unique test record suffix: {suffix}')
    start = datetime.now() + timedelta(days=2)
    event = {'title': 'Smoke test ' + suffix, 'description': 'Local integration test', 'location': 'Test room', 'startDateTime': start.isoformat(timespec='seconds'), 'endDateTime': (start + timedelta(hours=1)).isoformat(timespec='seconds'), 'capacity': 5, 'eventType': 'WORKSHOP'}
    call('/api/events', 'POST', event, student, expected=(403,))
    event_id = call('/api/events', 'POST', event, club)['id']
    assert call('/api/events/' + event_id + '/approve', 'PUT', token=admin)['status'] == 'APPROVED'
    assert any(e['id'] == event_id for e in call('/api/events/approved', token=student))
    print('PASS event creation, approval, discovery and role access')
    call('/api/bookmarks/' + event_id, 'POST', token=student)
    assert any(e['eventId'] == event_id for e in call('/api/bookmarks', token=student))
    call('/api/bookmarks/' + event_id, 'DELETE', token=student)
    print('Bookmark creation and removal passed')
    call('/api/registrations/' + event_id, 'POST', token=student)
    reg = next(r for r in call('/api/registrations/my', token=student) if r['eventId'] == event_id)
    assert reg['status'] == 'CONFIRMED'
    assert call('/api/tickets/' + reg['registrationId'] + '/qr', token=student, raw=True).startswith(b'\x89PNG\r\n\x1a\n')
    assert b'BEGIN:VCALENDAR' in call('/api/registrations/' + event_id + '/calendar', token=student, raw=True)
    call('/api/registrations/' + event_id, 'DELETE', token=student)
    print('Registration cancellation passed; recreating registration for check-in')
    call('/api/registrations/' + event_id, 'POST', token=student)
    reg = next(r for r in call('/api/registrations/my', token=student) if r['eventId'] == event_id)
    call('/api/registrations/check-in', 'POST', {'ticketCode': reg['ticketCode']}, club)
    assert call('/api/registrations/' + event_id + '/attendance-statistics', token=club)['attended'] == 1
    print('PASS bookmarks, registration, cancellation, QR, calendar and check-in')
    call('/api/announcements', 'POST', {'title':'Smoke ' + suffix,'body':'Integration check','priority':True}, admin)
    assert any(suffix in a['title'] for a in call('/api/announcements', token=student))
    assert isinstance(call('/api/notifications/my', token=student), list)
    call('/api/career-opportunities', 'POST', {'title':'Smoke ' + suffix,'description':'Integration check','industrySector':'Technology','jobType':'Internship','applicableMajors':'Engineering'}, career)
    assert any(suffix in a['title'] for a in call('/api/career-opportunities', token=student))
    print('PASS announcements, notifications and career publishing')
    print('All smoke checks passed. Test records are retained in the local database.')

if __name__ == '__main__':
    try:
        main()
    except Exception as e:
        print('FAIL:', e, file=sys.stderr)
        sys.exit(1)
