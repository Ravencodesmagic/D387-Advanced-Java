import { Component, OnInit } from '@angular/core';
import { FormControl, FormGroup } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {

  constructor(private httpClient: HttpClient) {}

  /**
   * Uses the Spring application address when Angular is running
   * separately on port 4200. When the application is deployed,
   * it uses the address of the deployed application.
   */
  private baseURL: string = window.location.port === '4200'
    ? 'http://localhost:8080'
    : window.location.origin;

  /**
   * Stores the English and French welcome messages received
   * from the Spring REST controller.
   */
  welcomeMessages: string[] = [];

  /**
   * Stores the presentation time message received from
   * the Spring REST controller.
   */
  presentationMessage: string = '';

  private getUrl: string =
    this.baseURL + '/room/reservation/v1/';

  private postUrl: string =
    this.baseURL + '/room/reservation/v1';

  public submitted!: boolean;
  roomsearch!: FormGroup;
  rooms!: Room[];
  request!: ReserveRoomRequest;
  currentCheckInVal!: string;
  currentCheckOutVal!: string;

  /**
   * Initializes the reservation search form and loads the
   * hotel welcome and presentation information.
   */
  ngOnInit(): void {
    this.roomsearch = new FormGroup({
      checkin: new FormControl(' '),
      checkout: new FormControl(' ')
    });

    const roomsearchValueChanges$ =
      this.roomsearch.valueChanges;

    roomsearchValueChanges$.subscribe(value => {
      this.currentCheckInVal = value.checkin;
      this.currentCheckOutVal = value.checkout;
    });

    // Retrieve the welcome messages when the page loads.
    this.loadWelcomeMessages();

    // Retrieve the presentation time when the page loads.
    this.loadPresentationTime();
  }

  /**
   * Retrieves the English and French welcome messages from
   * the welcome REST endpoint.
   */
  loadWelcomeMessages(): void {
    this.httpClient
      .get<string[]>(this.baseURL + '/api/welcome')
      .subscribe(messages => {
        this.welcomeMessages = messages;
      });
  }

  /**
   * Retrieves the formatted presentation time message from
   * the presentation REST endpoint.
   */
  loadPresentationTime(): void {
    this.httpClient
      .get<PresentationTimeResponse>(
        this.baseURL + '/api/presentation'
      )
      .subscribe(response => {
        this.presentationMessage = response.message;
      });
  }

  /**
   * Searches for available rooms using the selected dates.
   */
  onSubmit(
    { value, valid }: {
      value: Roomsearch,
      valid: boolean
    }
  ): void {
    this.getAll().subscribe(rooms => {
      console.log(Object.values(rooms)[0]);
      this.rooms = <Room[]>Object.values(rooms)[0];
    });
  }

  /**
   * Creates a reservation request for the selected room.
   */
  reserveRoom(value: string): void {
    this.request = new ReserveRoomRequest(
      value,
      this.currentCheckInVal,
      this.currentCheckOutVal
    );

    this.createReservation(this.request);
  }

  /**
   * Sends a reservation request to the Spring application.
   */
  createReservation(body: ReserveRoomRequest): void {
    const options = {
      headers: new HttpHeaders().append('key', 'value')
    };

    this.httpClient
      .post(this.postUrl, body, options)
      .subscribe(response => console.log(response));
  }

  /**
   * Retrieves the available rooms for the selected dates.
   */
  getAll(): Observable<any> {
    return this.httpClient.get(
      this.baseURL +
      '/room/reservation/v1?checkin=' +
      this.currentCheckInVal +
      '&checkout=' +
      this.currentCheckOutVal,
      { responseType: 'json' }
    );
  }
}

/**
 * Defines the response returned by the presentation endpoint.
 */
export interface PresentationTimeResponse {
  message: string;
}

export interface Roomsearch {
  checkin: string;
  checkout: string;
}

export interface Room {
  id: string;
  roomNumber: string;
  price: string;
  links: string;
}

export class ReserveRoomRequest {
  roomId: string;
  checkin: string;
  checkout: string;

  constructor(
    roomId: string,
    checkin: string,
    checkout: string
  ) {
    this.roomId = roomId;
    this.checkin = checkin;
    this.checkout = checkout;
  }
}

/*
var ROOMS: Room[]=[
  {
  "id": "13932123",
  "roomNumber" : "409",
  "price" :"20",
  "links" : ""
},
{
  "id": "139324444",
  "roomNumber" : "509",
  "price" :"30",
  "links" : ""
},
{
  "id": "139324888",
  "roomNumber" : "609",
  "price" :"40",
  "links" : ""
}
] */

